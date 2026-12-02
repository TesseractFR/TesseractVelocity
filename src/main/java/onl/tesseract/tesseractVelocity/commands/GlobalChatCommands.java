package onl.tesseract.tesseractVelocity.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.velocitypowered.api.command.BrigadierCommand;
import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.tesseractVelocity.globalchat.GlobalChatManager;

import static com.mojang.brigadier.arguments.StringArgumentType.greedyString;

public final class GlobalChatCommands {
    private final ProxyServer proxy;

    public GlobalChatCommands(ProxyServer proxy) {
        this.proxy = proxy;
    }

    public void registerAll() {
        proxy.getCommandManager().register(
                proxy.getCommandManager().metaBuilder("globalchat").aliases("gc").build(),
                new BrigadierCommand(buildGlobalChat())
        );
    }

    private LiteralArgumentBuilder<CommandSource> buildGlobalChat() {
        return LiteralArgumentBuilder.<CommandSource>literal("globalchat")
                .requires(it -> it.hasPermission("tesseract.bungee.globalchat"))
                .executes(it -> {
                    CommandSource sender = it.getSource();
                    if (sender instanceof Player player) {
                        boolean enabled = GlobalChatManager.toggleGlobalChat(player);
                        String txt = enabled ? "Le chat global a été activé." : "Le chat global a été désactivé.";
                        player.sendMessage(Component.text(txt, NamedTextColor.GRAY));
                    }
                    return Command.SINGLE_SUCCESS;
                })
                .then(RequiredArgumentBuilder.<CommandSource, String>argument("message", greedyString()).executes(ctx -> {
                    CommandSource sender = ctx.getSource();
                    String message = ctx.getArgument("message", String.class);
                    if (sender instanceof Player player) {
                        GlobalChatManager.sendGlobalMessage(proxy, player, message);
                    } else {
                        GlobalChatManager.sendGlobalMessageFromConsole(proxy, message);
                    }
                    return Command.SINGLE_SUCCESS;
                }));
    }
}
