package onl.tesseract.tesseractVelocity.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.velocitypowered.api.command.BrigadierCommand;
import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.ProxyServer;
import net.kyori.adventure.text.Component;
import onl.tesseract.tesseractVelocity.domain.admin.PlayerInfo;
import onl.tesseract.tesseractVelocity.service.admin.AdminService;
import onl.tesseract.tesseractVelocity.utils.StringUtil;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.mojang.brigadier.arguments.StringArgumentType.word;

public final class AltsCommands {
    private final ProxyServer proxy;
    private final AdminService adminService;

    public AltsCommands(ProxyServer proxy, AdminService adminService) {
        this.proxy = proxy;
        this.adminService = adminService;
    }

    public void registerAll() {
        proxy.getCommandManager().register(
                proxy.getCommandManager().metaBuilder("alts").build(),
                new BrigadierCommand(buildAlts())
        );
    }

    private LiteralArgumentBuilder<CommandSource> buildAlts() {
        return LiteralArgumentBuilder.<CommandSource>literal("alts")
                .requires(it -> it.hasPermission("tesseract.admin.alts"))
                .then(RequiredArgumentBuilder.<CommandSource, String>argument("player", word())
                        .executes(ctx -> {
                            String playerName = ctx.getArgument("player", String.class);
                            handleAlts(ctx.getSource(), playerName);
                            return 1;
                        })
                );
    }

    private void handleAlts(CommandSource source, String playerName) {
        PlayerInfo info = adminService.getPlayerInfo(playerName);
        if (info == null) {
            source.sendMessage(Component.text("§cAucun joueur trouvé avec ce pseudo."));
            return;
        }
        String ip = info.getLastIp();
        if (StringUtil.isBlank(ip)) {
            source.sendMessage(Component.text("§7[ALTS] §fAucune IP connue pour ce joueur."));
            return;
        }
        List<PlayerInfo> players = adminService.getPlayersByIp(ip);
        List<PlayerInfo> alts = players.stream()
                .filter(it -> !Objects.equals(it.getPlayerId(), info.getPlayerId()))
                .collect(Collectors.toList());
        if (alts.isEmpty()) {
            source.sendMessage(Component.text("§7[ALTS] §fAucun autre compte connu sur l'IP §b" + ip + "§f."));
            return;
        }
        source.sendMessage(Component.text("§7[ALTS] §fComptes vus sur l'IP §b" + ip + "§f :"));
        String line = alts.stream().map(PlayerInfo::getName).collect(Collectors.joining(", "));
        source.sendMessage(Component.text("§8- §f" + line));
    }
}
