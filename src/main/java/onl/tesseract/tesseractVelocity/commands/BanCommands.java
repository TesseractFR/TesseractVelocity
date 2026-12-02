package onl.tesseract.tesseractVelocity.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.velocitypowered.api.command.BrigadierCommand;
import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import net.kyori.adventure.text.Component;
import onl.tesseract.tesseractVelocity.domain.admin.BanTarget;
import onl.tesseract.tesseractVelocity.domain.admin.PlayerInfo;
import onl.tesseract.tesseractVelocity.domain.player.PlayerId;
import onl.tesseract.tesseractVelocity.service.admin.AdminService;
import onl.tesseract.tesseractVelocity.utils.IpUtil;
import onl.tesseract.tesseractVelocity.utils.StringUtil;
import onl.tesseract.tesseractVelocity.utils.TimeParser;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;

import static com.mojang.brigadier.arguments.StringArgumentType.greedyString;
import static com.mojang.brigadier.arguments.StringArgumentType.word;

public final class BanCommands {
    private final ProxyServer proxy;
    private final AdminService adminService;

    public BanCommands(ProxyServer proxy, AdminService adminService) {
        this.proxy = proxy;
        this.adminService = adminService;
    }

    private static String getServerName(CommandSource source) {
        return source instanceof Player player ? player.getCurrentServer().get().getServerInfo().getName() : null;
    }

    public void registerAll() {
        proxy.getCommandManager().register(
                proxy.getCommandManager().metaBuilder("gban").build(),
                new BrigadierCommand(buildGban())
        );
        proxy.getCommandManager().register(
                proxy.getCommandManager().metaBuilder("gtempban").build(),
                new BrigadierCommand(buildGtempban())
        );
        proxy.getCommandManager().register(
                proxy.getCommandManager().metaBuilder("ban").build(),
                new BrigadierCommand(buildBan())
        );

        proxy.getCommandManager().register(
                proxy.getCommandManager().metaBuilder("tempban").build(),
                new BrigadierCommand(buildTempban())
        );

        proxy.getCommandManager().register(
                proxy.getCommandManager().metaBuilder("gunban").build(),
                new BrigadierCommand(buildGunban())
        );
        proxy.getCommandManager().register(
                proxy.getCommandManager().metaBuilder("unban").build(),
                new BrigadierCommand(buildUnban())
        );
    }

    private LiteralArgumentBuilder<CommandSource> buildGban() {
        return LiteralArgumentBuilder.<CommandSource>literal("gban")
                .requires(it -> it.hasPermission("tesseract.admin.gban"))
                .then(RequiredArgumentBuilder.<CommandSource, String>argument("target", word())
                        .suggests(this::playerSuggestions)
                        .then(RequiredArgumentBuilder.<CommandSource, String>argument("reason", greedyString())
                                .executes(ctx -> executeBan(ctx, true, false))));
    }

    private LiteralArgumentBuilder<CommandSource> buildGtempban() {
        return LiteralArgumentBuilder.<CommandSource>literal("gtempban")
                .requires(it -> it.hasPermission("tesseract.admin.gtempban"))
                .then(RequiredArgumentBuilder.<CommandSource, String>argument("target", word())
                        .suggests(this::playerSuggestions)
                        .then(RequiredArgumentBuilder.<CommandSource, String>argument("time", word())
                                .then(RequiredArgumentBuilder.<CommandSource, String>argument("reason", greedyString())
                                        .executes(ctx -> executeBan(ctx, true, true)))));
    }

    private LiteralArgumentBuilder<CommandSource> buildBan() {
        return LiteralArgumentBuilder.<CommandSource>literal("ban")
                .requires(it -> it.hasPermission("tesseract.admin.ban"))
                .then(RequiredArgumentBuilder.<CommandSource, String>argument("target", word())
                        .suggests(this::playerSuggestions)
                        .then(RequiredArgumentBuilder.<CommandSource, String>argument("reason", greedyString())
                                .executes(ctx -> executeBan(ctx, false, false))));
    }

    private LiteralArgumentBuilder<CommandSource> buildTempban() {
        return LiteralArgumentBuilder.<CommandSource>literal("tempban")
                .requires(it -> it.hasPermission("tesseract.admin.tempban"))
                .then(RequiredArgumentBuilder.<CommandSource, String>argument("target", word())
                        .suggests(this::playerSuggestions)
                        .then(RequiredArgumentBuilder.<CommandSource, String>argument("time", word())
                                .then(RequiredArgumentBuilder.<CommandSource, String>argument("reason", greedyString())
                                        .executes(ctx -> executeBan(ctx, false, true)))));
    }

    private LiteralArgumentBuilder<CommandSource> buildGunban() {
        return LiteralArgumentBuilder.<CommandSource>literal("gunban")
                .requires(it -> it.hasPermission("tesseract.admin.gunban"))
                .then(RequiredArgumentBuilder.<CommandSource, String>argument("target", word())
                        .suggests(this::playerSuggestions)
                        .then(RequiredArgumentBuilder.<CommandSource, String>argument("reason", greedyString())
                                .executes(ctx -> executeUnban(ctx, true))));
    }

    private LiteralArgumentBuilder<CommandSource> buildUnban() {
        return LiteralArgumentBuilder.<CommandSource>literal("unban")
                .requires(it -> it.hasPermission("tesseract.admin.unban"))
                .then(RequiredArgumentBuilder.<CommandSource, String>argument("target", word())
                        .suggests(this::playerSuggestions)
                        .then(RequiredArgumentBuilder.<CommandSource, String>argument("reason", greedyString())
                                .executes(ctx -> executeUnban(ctx, false))));
    }

    private int executeBan(CommandContext<CommandSource> ctx, boolean global, boolean temporary) {
        CommandSource source = ctx.getSource();
        String target = ctx.getArgument("target", String.class);
        String reason = ctx.getArgument("reason", String.class);

        Duration duration = null;
        if (temporary) {
            String timeStr = ctx.getArgument("time", String.class);
            duration = TimeParser.parse(timeStr);
            if (duration == null) {
                source.sendMessage(Component.text("§cFormat de durée invalide. Ex: 30d, 10m, 1h, 2mo"));
                return 0;
            }
        }

        String sourceServer;
        if (global) {
            sourceServer = null;
        } else {
            String server = source instanceof Player player ? player.getCurrentServer().get().getServerInfo().getName() : null;
            if (server == null) {
                source.sendMessage(Component.text("§cCette commande ne peut être utilisée que par un joueur connecté."));
                return 0;
            }
            sourceServer = server;
        }

        String staff = source instanceof Player player ? player.getUsername() : null;
        BanTarget targetObj = resolveTarget(proxy, target);
        if (targetObj == null) {
            source.sendMessage(Component.text("§cCible invalide: utilisez un pseudo en ligne ou une IPv4 valide."));
            return 0;
        }
        boolean success = adminService.ban(targetObj, reason, sourceServer, duration, staff);

        if (!success) {
            source.sendMessage(Component.text("§cLe bannissement de " + target + " a échoué."));
            return 0;
        }

        String scope = global ? "globalement" : "localement";
        String temp = duration != null ? " temporairement (" + formatDuration(duration) + ")" : "";

        source.sendMessage(Component.text("§a" + target + " a été banni" + temp + " " + scope + " pour: " + reason));
        return Command.SINGLE_SUCCESS;
    }

    private int executeUnban(CommandContext<CommandSource> ctx, boolean global) {
        CommandSource source = ctx.getSource();
        String target = ctx.getArgument("target", String.class);
        String reason = ctx.getArgument("reason", String.class);

        String staff = source instanceof Player player ? player.getUsername() : null;
        BanTarget banTarget = resolveTarget(proxy, target);
        if (banTarget == null) {
            source.sendMessage(Component.text("§cCible invalide: utilisez un pseudo en ligne ou une IPv4 valide."));
            return 0;
        }

        boolean success = adminService.unban(banTarget, reason, global ? null : getServerName(source), staff);

        if (!success) {
            source.sendMessage(Component.text("§cLe débanissement de " + target + " a échoué. Vérifiez que le joueur est bien banni."));
            return 0;
        }

        String scope = global ? "globalement" : "localement";
        source.sendMessage(Component.text("§a" + target + " a été débanni " + scope + " pour: " + reason));
        return Command.SINGLE_SUCCESS;
    }

    private String formatDuration(Duration duration) {
        if (duration.toDays() >= 30) return (duration.toDays() / 30) + " mois";
        if (duration.toDays() >= 1) return duration.toDays() + " jours";
        if (duration.toHours() >= 1) return duration.toHours() + " heures";
        if (duration.toMinutes() >= 1) return duration.toMinutes() + " minutes";
        return duration.getSeconds() + " secondes";
    }

    private BanTarget resolveTarget(ProxyServer proxy, String input) {
        if (IpUtil.isValidIPv4(input)) return new BanTarget.Ip(input);

        Player online = proxy.getPlayer(input).orElse(null);
        PlayerId player;
        if (online != null) {
            player = PlayerId.of(online.getUniqueId());
        } else {
            PlayerInfo info = adminService.getPlayerInfo(input);
            player = info != null ? info.getPlayerId() : null;
        }
        return player != null ? new BanTarget.Player(player) : null;
    }

    private CompletableFuture<Suggestions> playerSuggestions(
            CommandContext<CommandSource> ctx,
            SuggestionsBuilder builder
    ) {
        adminService.getPlayers(builder.getRemaining()).stream()
                .map(PlayerInfo::getName)
                .filter(it -> StringUtil.startsWithIgnoreCase(it, builder.getRemaining()))
                .forEach(builder::suggest);

        return builder.buildFuture();
    }
}
