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

public final class MuteCommands {
    private final ProxyServer proxy;
    private final AdminService adminService;

    public MuteCommands(ProxyServer proxy, AdminService adminService) {
        this.proxy = proxy;
        this.adminService = adminService;
    }

    public void registerAll() {
        proxy.getCommandManager().register(
                proxy.getCommandManager().metaBuilder("gmute").build(),
                new BrigadierCommand(buildGmute())
        );
        proxy.getCommandManager().register(
                proxy.getCommandManager().metaBuilder("gtempmute").build(),
                new BrigadierCommand(buildGtempmute())
        );
        proxy.getCommandManager().register(
                proxy.getCommandManager().metaBuilder("mute").build(),
                new BrigadierCommand(buildMute())
        );
        proxy.getCommandManager().register(
                proxy.getCommandManager().metaBuilder("tempmute").build(),
                new BrigadierCommand(buildTempmute())
        );
        proxy.getCommandManager().register(
                proxy.getCommandManager().metaBuilder("gunmute").build(),
                new BrigadierCommand(buildGunmute())
        );
        proxy.getCommandManager().register(
                proxy.getCommandManager().metaBuilder("unmute").build(),
                new BrigadierCommand(buildUnmute())
        );
    }

    private LiteralArgumentBuilder<CommandSource> buildGmute() {
        return LiteralArgumentBuilder.<CommandSource>literal("gmute")
                .requires(it -> it.hasPermission("tesseract.admin.gmute"))
                .then(RequiredArgumentBuilder.<CommandSource, String>argument("target", word())
                        .suggests(this::playerSuggestions)
                        .then(RequiredArgumentBuilder.<CommandSource, String>argument("reason", greedyString())
                                .executes(ctx -> executeMute(ctx, true, false))
                        )
                );
    }

    private LiteralArgumentBuilder<CommandSource> buildGtempmute() {
        return LiteralArgumentBuilder.<CommandSource>literal("gtempmute")
                .requires(it -> it.hasPermission("tesseract.admin.gtempmute"))
                .then(RequiredArgumentBuilder.<CommandSource, String>argument("target", word())
                        .suggests(this::playerSuggestions)
                        .then(RequiredArgumentBuilder.<CommandSource, String>argument("time", word())
                                .then(RequiredArgumentBuilder.<CommandSource, String>argument("reason", greedyString())
                                        .executes(ctx -> executeMute(ctx, true, true))
                                )
                        )
                );
    }

    private LiteralArgumentBuilder<CommandSource> buildMute() {
        return LiteralArgumentBuilder.<CommandSource>literal("mute")
                .requires(it -> it.hasPermission("tesseract.admin.mute"))
                .then(RequiredArgumentBuilder.<CommandSource, String>argument("target", word())
                        .suggests(this::playerSuggestions)
                        .then(RequiredArgumentBuilder.<CommandSource, String>argument("reason", greedyString())
                                .executes(ctx -> executeMute(ctx, false, false))
                        )
                );
    }

    private LiteralArgumentBuilder<CommandSource> buildTempmute() {
        return LiteralArgumentBuilder.<CommandSource>literal("tempmute")
                .requires(it -> it.hasPermission("tesseract.admin.tempmute"))
                .then(RequiredArgumentBuilder.<CommandSource, String>argument("target", word())
                        .suggests(this::playerSuggestions)
                        .then(RequiredArgumentBuilder.<CommandSource, String>argument("time", word())
                                .then(RequiredArgumentBuilder.<CommandSource, String>argument("reason", greedyString())
                                        .executes(ctx -> executeMute(ctx, false, true))
                                )
                        )
                );
    }

    private LiteralArgumentBuilder<CommandSource> buildGunmute() {
        return LiteralArgumentBuilder.<CommandSource>literal("gunmute")
                .requires(it -> it.hasPermission("tesseract.admin.gunmute"))
                .then(RequiredArgumentBuilder.<CommandSource, String>argument("target", word())
                        .suggests(this::playerSuggestions)
                        .then(RequiredArgumentBuilder.<CommandSource, String>argument("reason", greedyString())
                                .executes(ctx -> executeUnmute(ctx, true))
                        )
                );
    }

    private LiteralArgumentBuilder<CommandSource> buildUnmute() {
        return LiteralArgumentBuilder.<CommandSource>literal("unmute")
                .requires(it -> it.hasPermission("tesseract.admin.unmute"))
                .then(RequiredArgumentBuilder.<CommandSource, String>argument("target", word())
                        .suggests(this::playerSuggestions)
                        .then(RequiredArgumentBuilder.<CommandSource, String>argument("reason", greedyString())
                                .executes(ctx -> executeUnmute(ctx, false))
                        )
                );
    }

    private int executeMute(CommandContext<CommandSource> ctx, boolean global, boolean temporary) {
        CommandSource source = ctx.getSource();
        String targetInput = ctx.getArgument("target", String.class);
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

        BanTarget target = resolveTarget(targetInput);
        if (target == null) {
            source.sendMessage(Component.text("§cCible invalide: utilisez un pseudo en ligne ou une IPv4 valide."));
            return 0;
        }

        String staff = source instanceof Player player ? player.getUsername() : null;
        boolean success = adminService.mute(target, reason, sourceServer, duration, staff);

        if (!success) {
            source.sendMessage(Component.text("§cLe mute de " + targetInput + " a échoué."));
            return 0;
        }

        String scope = global ? "globalement" : "localement";
        String temp = duration != null ? " temporairement (" + formatDuration(duration) + ")" : "";

        source.sendMessage(Component.text("§a" + targetInput + " a été mute" + temp + " " + scope + " pour: " + reason));
        return Command.SINGLE_SUCCESS;
    }

    private String formatDuration(Duration duration) {
        if (duration.toDays() >= 30) return (duration.toDays() / 30) + " mois";
        if (duration.toDays() >= 1) return duration.toDays() + " jours";
        if (duration.toHours() >= 1) return duration.toHours() + " heures";
        if (duration.toMinutes() >= 1) return duration.toMinutes() + " minutes";
        return duration.getSeconds() + " secondes";
    }

    private int executeUnmute(CommandContext<CommandSource> ctx, boolean global) {
        CommandSource source = ctx.getSource();
        String targetInput = ctx.getArgument("target", String.class);
        String reason = ctx.getArgument("reason", String.class);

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

        BanTarget target = resolveTarget(targetInput);
        if (target == null) {
            source.sendMessage(Component.text("§cCible invalide: utilisez un pseudo en ligne ou une IPv4 valide."));
            return 0;
        }

        String staff = source instanceof Player player ? player.getUsername() : null;
        boolean success = adminService.unmute(target, reason, sourceServer, staff);

        if (!success) {
            source.sendMessage(Component.text("§cLe unmute de " + targetInput + " a échoué. Vérifiez que la personne est bien mute."));
            return 0;
        }

        String scope = global ? "globalement" : "localement";
        source.sendMessage(Component.text("§a" + targetInput + " a été démute " + scope + " pour: " + reason));
        return Command.SINGLE_SUCCESS;
    }

    private BanTarget resolveTarget(String input) {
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
