package onl.tesseract.tesseractVelocity.globalchat;

import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import onl.tesseract.tesseractVelocity.domain.player.PlayerId;

import java.util.HashSet;
import java.util.Set;

public final class GlobalChatManager {
    private static final Set<PlayerId> enabledGlobalChats = new HashSet<>();

    private static final Component PREFIX = Component.text("[", NamedTextColor.DARK_PURPLE)
            .append(Component.text("Global", NamedTextColor.LIGHT_PURPLE, TextDecoration.BOLD))
            .append(Component.text("]", NamedTextColor.DARK_PURPLE).decorate(TextDecoration.BOLD))
            .append(Component.text(" ", NamedTextColor.GRAY));

    private GlobalChatManager() {
    }

    public static boolean toggleGlobalChat(Player player) {
        PlayerId id = PlayerId.of(player.getUniqueId());
        if (enabledGlobalChats.contains(id)) {
            enabledGlobalChats.remove(id);
            return false;
        } else {
            enabledGlobalChats.add(id);
            return true;
        }
    }

    public static boolean isGlobalChatToggled(Player player) {
        return enabledGlobalChats.contains(PlayerId.of(player.getUniqueId()));
    }

    public static void sendGlobalMessage(ProxyServer server, Player from, String message) {
        String serverName = from.getCurrentServer().map(it -> it.getServerInfo().getName()).orElse("-");
        Component formatted = PREFIX
                .append(Component.text("(", NamedTextColor.GRAY).decorate(TextDecoration.ITALIC))
                .append(Component.text(serverName, NamedTextColor.GRAY).decorate(TextDecoration.ITALIC))
                .append(Component.text(") ", NamedTextColor.GRAY).decorate(TextDecoration.ITALIC))
                .append(Component.text(from.getUsername(), NamedTextColor.AQUA))
                .append(Component.text(" » ", NamedTextColor.GRAY))
                .append(Component.text(message, NamedTextColor.WHITE));
        server.getAllPlayers().forEach(it -> it.sendMessage(formatted));
    }

    public static void sendGlobalMessageFromConsole(ProxyServer server, String message) {
        Component formatted = PREFIX
                .append(Component.text("(global) ", NamedTextColor.GRAY).decorate(TextDecoration.ITALIC))
                .append(Component.text("CONSOLE", NamedTextColor.GOLD))
                .append(Component.text(" » ", NamedTextColor.GRAY))
                .append(Component.text(message, NamedTextColor.WHITE));
        server.getAllPlayers().forEach(it -> it.sendMessage(formatted));
    }
}
