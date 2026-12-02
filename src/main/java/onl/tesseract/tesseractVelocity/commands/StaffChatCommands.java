package onl.tesseract.tesseractVelocity.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.velocitypowered.api.command.BrigadierCommand;
import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import onl.tesseract.tesseractVelocity.staffchat.StaffChatManager;

import static com.mojang.brigadier.arguments.StringArgumentType.greedyString;

public final class StaffChatCommands {
    private final ProxyServer proxy;

    private final Component PREFIX = Component.text("[", NamedTextColor.GOLD)
            .decorate(TextDecoration.BOLD)
            .append(Component.text("Staff", NamedTextColor.YELLOW))
            .append(Component.text("]", NamedTextColor.GOLD).decorate(TextDecoration.BOLD))
            .append(Component.text(" ", NamedTextColor.GRAY));

    public StaffChatCommands(ProxyServer proxy) {
        this.proxy = proxy;
    }

    public void registerAll() {
        proxy.getCommandManager().register(
                proxy.getCommandManager().metaBuilder("staffchat").aliases("staffc", "stc").build(),
                new BrigadierCommand(buildStaffChat())
        );
        proxy.getCommandManager().register(
                proxy.getCommandManager().metaBuilder("globalstaffchat").aliases("gstaffc", "gstc").build(),
                new BrigadierCommand(buildGlobalStaffChat())
        );
    }

    private LiteralArgumentBuilder<CommandSource> buildStaffChat() {
        return LiteralArgumentBuilder.<CommandSource>literal("staffchat")
                .requires(it -> it.hasPermission("tesseract.bungee.staffchat"))
                .executes(ctx -> {
                    CommandSource sender = ctx.getSource();
                    if (!(sender instanceof Player player)) return Command.SINGLE_SUCCESS;
                    boolean enabled = StaffChatManager.toggleStaffChat(player);
                    Component msg = enabled
                            ? Component.text("Le chat staff a été activé.", NamedTextColor.GRAY)
                            : Component.text("Le chat staff a été désactivé.", NamedTextColor.GRAY);
                    player.sendMessage(PREFIX.append(msg));
                    return Command.SINGLE_SUCCESS;
                })
                .then(RequiredArgumentBuilder.<CommandSource, String>argument("message", greedyString())
                        .executes(this::executeSendStaff));
    }

    private int executeSendStaff(CommandContext<CommandSource> ctx) {
        CommandSource sender = ctx.getSource();
        if (!(sender instanceof Player player)) return Command.SINGLE_SUCCESS;
        String message = ctx.getArgument("message", String.class);
        StaffChatManager.sendStaffMessage(proxy, player, message);
        return Command.SINGLE_SUCCESS;
    }

    private LiteralArgumentBuilder<CommandSource> buildGlobalStaffChat() {
        return LiteralArgumentBuilder.<CommandSource>literal("globalstaffchat")
                .requires(it -> it.hasPermission("tesseract.bungee.staffchat"))
                .executes(ctx -> {
                    CommandSource sender = ctx.getSource();
                    if (sender instanceof Player player) {
                        boolean enabled = StaffChatManager.toggleGlobalStaffChat(player);
                        Component msg = enabled
                                ? Component.text("Le chat staff global a été activé.", NamedTextColor.GRAY)
                                : Component.text("Le chat staff global a été désactivé.", NamedTextColor.GRAY);
                        player.sendMessage(PREFIX.append(msg));
                    }
                    return Command.SINGLE_SUCCESS;
                })
                .then(RequiredArgumentBuilder.<CommandSource, String>argument("message", greedyString())
                        .executes(this::executeSendGlobal));
    }

    private int executeSendGlobal(CommandContext<CommandSource> ctx) {
        CommandSource sender = ctx.getSource();
        String message = ctx.getArgument("message", String.class);
        if (sender instanceof Player player) {
            StaffChatManager.sendGlobalStaffMessage(proxy, player, message);
        } else {
            StaffChatManager.sendGlobalStaffMessageFromConsole(proxy, message);
        }
        return Command.SINGLE_SUCCESS;
    }
}
