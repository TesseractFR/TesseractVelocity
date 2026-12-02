package onl.tesseract.tesseractVelocity.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.velocitypowered.api.command.BrigadierCommand;
import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.ProxyServer;
import net.kyori.adventure.text.Component;
import onl.tesseract.tesseractVelocity.Hibernate;
import onl.tesseract.tesseractVelocity.config.Config;

public final class ReloadCommands {
    private final ProxyServer proxy;

    public ReloadCommands(ProxyServer proxy) {
        this.proxy = proxy;
    }

    public void registerAll() {
        proxy.getCommandManager().register(
                proxy.getCommandManager().metaBuilder("reload").build(),
                new BrigadierCommand(buildReload())
        );
    }

    private LiteralArgumentBuilder<CommandSource> buildReload() {
        return LiteralArgumentBuilder.<CommandSource>literal("treload")
                .requires(it -> it.hasPermission("tesseract.admin.reload"))
                .executes(ctx -> {
                    try {
                        Config.load();
                        Hibernate.init(Config.getDbAdmin());
                        ctx.getSource().sendMessage(Component.text("§aConfig rechargée et connexion DB re-initialisée."));
                    } catch (Exception e) {
                        ctx.getSource().sendMessage(Component.text("§cÉchec du reload: " + e.getMessage()));
                    }
                    return 1;
                });
    }
}
