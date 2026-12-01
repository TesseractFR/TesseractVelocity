package onl.tesseract.tesseractVelocity.controller.command.chat;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.velocitypowered.api.command.BrigadierCommand;
import com.velocitypowered.api.command.CommandMeta;
import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.tesseractVelocity.TesseractVelocity;
import onl.tesseract.tesseractVelocity.domain.player.PlayerId;

import java.time.Duration;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

public final class ServerCommands {
    private final ProxyServer proxy;
    private final TesseractVelocity plugin;

    private final Set<PlayerId> teleporting = new HashSet<>();

    public ServerCommands(ProxyServer proxy, TesseractVelocity plugin) {
        this.proxy = proxy;
        this.plugin = plugin;
    }

    public void registerAll() {
        // Register one command per available server
        proxy.getAllServers().forEach(reg -> {
            String name = reg.getServerInfo().getName();
            CommandMeta meta = proxy.getCommandManager().metaBuilder(name).build();
            proxy.getCommandManager().register(meta, new BrigadierCommand(buildServerCommand(name)));
        });
    }

    private LiteralArgumentBuilder<CommandSource> buildServerCommand(String name) {
        return LiteralArgumentBuilder.<CommandSource>literal(name)
                .requires(it -> it.hasPermission("tesseract.bungee.server." + name))
                .executes(ctx -> {
                    CommandSource source = ctx.getSource();
                    if (!(source instanceof Player src)) return Command.SINGLE_SUCCESS;

                    String current = src.getCurrentServer().map(it -> it.getServerInfo().getName()).orElse("");
                    if (current.equalsIgnoreCase(name)) {
                        src.sendMessage(Component.text("Vous êtes déjà sur " + name, NamedTextColor.YELLOW));
                        return Command.SINGLE_SUCCESS;
                    }

                    if (teleporting.contains(PlayerId.of(src.getUniqueId()))) {
                        src.sendMessage(Component.text("Téléportation déjà en cours vers " + name, NamedTextColor.RED));
                        return Command.SINGLE_SUCCESS;
                    }

                    src.sendMessage(Component.text("Téléportation vers " + name + "...", NamedTextColor.GOLD));
                    teleporting.add(PlayerId.of(src.getUniqueId()));

                    proxy.getScheduler().buildTask(plugin, (Runnable) () -> {
                        Optional<RegisteredServer> reg = proxy.getServer(name);
                        if (reg.isPresent()) {
                            src.createConnectionRequest(reg.get()).connect();
                        }
                        teleporting.remove(PlayerId.of(src.getUniqueId()));
                    }).delay(Duration.ofMillis(10)).schedule();

                    return Command.SINGLE_SUCCESS;
                });
    }
}
