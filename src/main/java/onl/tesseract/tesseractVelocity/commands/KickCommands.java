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
import onl.tesseract.tesseractVelocity.domain.player.PlayerId;
import onl.tesseract.tesseractVelocity.service.admin.AdminService;
import onl.tesseract.tesseractVelocity.utils.IpUtil;
import onl.tesseract.tesseractVelocity.utils.StringUtil;

import java.util.concurrent.CompletableFuture;

import static com.mojang.brigadier.arguments.StringArgumentType.greedyString;
import static com.mojang.brigadier.arguments.StringArgumentType.word;

public final class KickCommands {
    private final ProxyServer proxy;
    private final AdminService adminService;

    public KickCommands(ProxyServer proxy, AdminService adminService) {
        this.proxy = proxy;
        this.adminService = adminService;
    }

    public void registerAll() {
        proxy.getCommandManager().register(
                proxy.getCommandManager().metaBuilder("gkick").build(),
                new BrigadierCommand(buildGkick())
        );
        proxy.getCommandManager().register(
                proxy.getCommandManager().metaBuilder("kick").build(),
                new BrigadierCommand(buildKick())
        );
    }

    private LiteralArgumentBuilder<CommandSource> buildGkick() {
        return LiteralArgumentBuilder.<CommandSource>literal("gkick")
                .requires(it -> it.hasPermission("tesseract.admin.gkick"))
                .then(RequiredArgumentBuilder.<CommandSource, String>argument("target", word())
                        .suggests(this::playerSuggestions)
                        .then(RequiredArgumentBuilder.<CommandSource, String>argument("reason", greedyString())
                                .executes(ctx -> executeKick(ctx, true))
                        )
                );
    }

    private LiteralArgumentBuilder<CommandSource> buildKick() {
        return LiteralArgumentBuilder.<CommandSource>literal("kick")
                .requires(it -> it.hasPermission("tesseract.admin.kick"))
                .then(RequiredArgumentBuilder.<CommandSource, String>argument("target", word())
                        .suggests(this::playerSuggestions)
                        .then(RequiredArgumentBuilder.<CommandSource, String>argument("reason", greedyString())
                                .executes(ctx -> executeKick(ctx, false))
                        )
                );
    }

    private int executeKick(CommandContext<CommandSource> ctx, boolean global) {
        CommandSource source = ctx.getSource();
        String input = ctx.getArgument("target", String.class);
        String reason = ctx.getArgument("reason", String.class);

        String serverName;
        if (global) {
            serverName = null;
        } else {
            String s = source instanceof Player player ? player.getCurrentServer().get().getServerInfo().getName() : null;
            if (s == null) {
                source.sendMessage(Component.text("§cCette commande ne peut être utilisée que par un joueur connecté."));
                return 0;
            }
            serverName = s;
        }

        BanTarget target = resolveTarget(input);
        if (target == null) {
            source.sendMessage(Component.text("§cCible invalide: utilisez un pseudo en ligne ou une IPv4 valide."));
            return 0;
        }

        String staff = source instanceof Player player ? player.getUsername() : null;
        boolean ok = adminService.kick(target, reason, serverName, staff);
        if (!ok) {
            source.sendMessage(Component.text("§cAucun joueur trouvé à kicker pour la cible donnée."));
            return 0;
        }
        source.sendMessage(Component.text("§aKick exécuté."));
        return Command.SINGLE_SUCCESS;
    }

    private BanTarget resolveTarget(String input) {
        // If IPv4, target IP; else try online player by name
        if (IpUtil.isValidIPv4(input)) return new BanTarget.Ip(input);
        Player player = proxy.getPlayer(input).orElse(null);
        return player != null ? new BanTarget.Player(PlayerId.of(player.getUniqueId())) : null;
    }

    private CompletableFuture<Suggestions> playerSuggestions(
            CommandContext<CommandSource> ctx,
            SuggestionsBuilder builder
    ) {
        proxy.getAllPlayers().stream()
                .map(Player::getUsername)
                .filter(it -> StringUtil.startsWithIgnoreCase(it, builder.getRemaining()))
                .forEach(builder::suggest);

        return builder.buildFuture();
    }
}
