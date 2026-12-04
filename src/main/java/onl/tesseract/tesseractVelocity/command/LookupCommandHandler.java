package onl.tesseract.tesseractVelocity.command;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.velocitypowered.api.command.BrigadierCommand;
import com.velocitypowered.api.command.CommandSource;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import onl.tesseract.tesseractVelocity.domain.admin.Ban;
import onl.tesseract.tesseractVelocity.domain.admin.PlayerInfo;
import onl.tesseract.tesseractVelocity.domain.admin.Sanctions;
import onl.tesseract.tesseractVelocity.service.admin.AdminService;
import onl.tesseract.tesseractVelocity.utils.IpUtil;
import onl.tesseract.tesseractVelocity.utils.StringUtil;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import static net.kyori.adventure.text.format.NamedTextColor.GRAY;
import static net.kyori.adventure.text.format.NamedTextColor.GREEN;
import static net.kyori.adventure.text.format.NamedTextColor.RED;
import static net.kyori.adventure.text.format.NamedTextColor.WHITE;
import static net.kyori.adventure.text.format.NamedTextColor.YELLOW;

public final class LookupCommandHandler {
    private final AdminService adminService;

    public LookupCommandHandler(AdminService adminService) {
        this.adminService = adminService;
    }

    public BrigadierCommand createBrigadierCommand() {
        LiteralCommandNode<CommandSource> node = LiteralArgumentBuilder.<CommandSource>literal("lookup")
                .requires(source -> source.hasPermission("tesseract.admin.lookup"))
                .then(
                        RequiredArgumentBuilder.<CommandSource, String>argument("target", StringArgumentType.word())
                                .executes(ctx -> {
                                    CommandSource source = ctx.getSource();
                                    String target = StringArgumentType.getString(ctx, "target");
                                    handleLookup(source, target);
                                    return 1;
                                })
                                .suggests(this::playerSuggestions)
                )
                .build();

        return new BrigadierCommand(node);
    }

    private void handleLookup(CommandSource source, String target) {
        if (isIp(target)) {
            handleIpLookup(source, target);
        } else {
            handlePlayerLookup(source, target);
        }
    }

    private boolean isIp(String input) {
        return IpUtil.isValidIPv4(input);
    }

    private void handlePlayerLookup(CommandSource source, String playerName) {
        PlayerInfo info = adminService.getPlayerInfo(playerName);
        if (info == null) {
            source.sendMessage(Component.text("Aucun joueur trouvé avec ce pseudo.", RED));
            return;
        }

        Ban activeBan = adminService.getActiveBan(info.getPlayerId(), info.getLastIp(), null);
        boolean isMuted = adminService.isMuted(info.getPlayerId());
        Sanctions sanctions = adminService.countTotalSanctions(info.getPlayerId());

        Component banText;
        if (activeBan == null) {
            banText = Component.text("Aucun", GREEN);
        } else if (activeBan.getServer() == null) {
            banText = Component.text("Oui (global)", RED);
        } else {
            banText = Component.text("Oui (serveur: " + activeBan.getServer() + ")", YELLOW);
        }

        Component muteText = isMuted ? Component.text("Oui", RED) : Component.text("Non", GREEN);

        TextComponent.Builder msg = Component.text()
                .append(Component.text("§7[LOOKUP] ", GRAY))
                .append(Component.text("Joueur : ", GRAY)).append(Component.text(info.getName(), WHITE)).append(Component.newline())
                .append(Component.text("Première connexion : ", GRAY)).append(Component.text(String.valueOf(info.getFirstJoin()), WHITE)).append(Component.newline())
                .append(Component.text("Dernière connexion : ", GRAY)).append(Component.text(String.valueOf(info.getLastSeen()), WHITE)).append(Component.newline())
                .append(Component.text("Dernière IP : ", GRAY)).append(Component.text(info.getLastIp() != null ? info.getLastIp() : "inconnue", WHITE)).append(Component.newline())
                .append(Component.text("Ban actif : ", GRAY)).append(banText).append(Component.newline())
                .append(Component.text("Mute actif : ", GRAY)).append(muteText).append(Component.newline())
                .append(Component.text("Sanctions totales : ", GRAY))
                .append(Component.text(sanctions.bans() + " ban(s), " + sanctions.mutes() + " mute(s), " + sanctions.kicks() + " kick(s)", WHITE)).append(Component.newline())
                .append(Component.text("Astuce: /history ", GRAY)).append(Component.text(info.getName(), WHITE)).append(Component.text(" pour les détails.", GRAY));

        source.sendMessage(msg);
    }

    private void handleIpLookup(CommandSource source, String ip) {
        List<PlayerInfo> players = adminService.getPlayersByIp(ip);
        Ban activeBan = adminService.getActiveBan(null, ip, null);
        Sanctions sanctions = adminService.countActiveSanctionsByIp(ip);

        Component banText;
        if (activeBan == null) {
            banText = Component.text("Aucun", GREEN);
        } else if (activeBan.getServer() == null) {
            banText = Component.text("Oui (global)", RED);
        } else {
            banText = Component.text("Oui (serveur: " + activeBan.getServer() + ")", YELLOW);
        }

        Component playerList;
        if (players.isEmpty()) {
            playerList = Component.text("Aucun", RED);
        } else {
            playerList = Component.text(players.stream().map(PlayerInfo::getName).collect(Collectors.joining(", ")), WHITE);
        }

        TextComponent.Builder msg = Component.text()
                .append(Component.text("§7[LOOKUP] ", GRAY))
                .append(Component.text("Adresse IP : ", GRAY)).append(Component.text(ip, WHITE)).append(Component.newline())
                .append(Component.text("Joueurs connus : ", GRAY)).append(playerList).append(Component.newline())
                .append(Component.text("Ban actif : ", GRAY)).append(banText).append(Component.newline())
                .append(Component.text("Sanctions actives : ", GRAY))
                .append(Component.text(sanctions.bans() + " ban(s), " + sanctions.mutes() + " mute(s), " + sanctions.kicks() + " kick(s)", WHITE));

        source.sendMessage(msg);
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
