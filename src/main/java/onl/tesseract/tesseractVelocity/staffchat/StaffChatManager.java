package onl.tesseract.tesseractVelocity.staffchat;

import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.ServerConnection;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import onl.tesseract.tesseractVelocity.domain.player.PlayerId;

import java.util.HashSet;
import java.util.Set;

public final class StaffChatManager {
    private static final Set<PlayerId> enabledChats = new HashSet<>();
    private static final Set<PlayerId> enabledGlobalChats = new HashSet<>();

    private static final Component PREFIX = Component.text("[", NamedTextColor.GOLD)
            .decorate(TextDecoration.BOLD)
            .append(Component.text("Staff", NamedTextColor.YELLOW))
            .append(Component.text("]", NamedTextColor.GOLD).decorate(TextDecoration.BOLD))
            .append(Component.text(" ", NamedTextColor.GRAY));

    private StaffChatManager() {
    }

    public static boolean toggleStaffChat(Player player) {
        PlayerId id = PlayerId.of(player.getUniqueId());
        if (enabledChats.contains(id)) {
            enabledChats.remove(id);
            return false;
        } else {
            enabledChats.add(id);
            return true;
        }
    }

    public static boolean isChatToggled(Player player) {
        return enabledChats.contains(PlayerId.of(player.getUniqueId()));
    }

    public static boolean toggleGlobalStaffChat(Player player) {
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

    public static void sendStaffMessage(ProxyServer server, Player from, String message) {
        ServerConnection current = from.getCurrentServer().orElse(null);
        if (current == null) return;
        Component formatted = formatFrom(from.getUsername(), message);
        current.getServer().getPlayersConnected().stream()
                .filter(it -> it.hasPermission("tesseract.velocity.staffchat"))
                .forEach(it -> it.sendMessage(formatted));
    }

    public static void sendGlobalStaffMessage(ProxyServer server, Player from, String message) {
        Component formatted = formatServer(from, message);
        server.getAllPlayers().stream()
                .filter(it -> it.hasPermission("tesseract.velocity.staffchat"))
                .forEach(it -> it.sendMessage(formatted));
    }

    public static void sendGlobalStaffMessageFromConsole(ProxyServer server, String message) {
        Component formatted = formatGlobal(message);
        server.getAllPlayers().stream()
                .filter(it -> it.hasPermission("tesseract.velocity.staffchat"))
                .forEach(it -> it.sendMessage(formatted));
    }

    private static Component formatFrom(String playerName, String message) {
        return PREFIX
                .append(Component.text(playerName, NamedTextColor.GOLD))
                .append(Component.text(" » ", NamedTextColor.GRAY))
                .append(Component.text(message, NamedTextColor.WHITE));
    }

    private static Component formatServer(Player player, String message) {
        String serverName = player.getCurrentServer().map(it -> it.getServerInfo().getName()).orElse("-");
        return PREFIX
                .append(Component.text("(", NamedTextColor.GRAY).decorate(TextDecoration.ITALIC))
                .append(Component.text(serverName, NamedTextColor.GRAY).decorate(TextDecoration.ITALIC))
                .append(Component.text(") ", NamedTextColor.GRAY).decorate(TextDecoration.ITALIC))
                .append(Component.text(player.getUsername(), NamedTextColor.GOLD))
                .append(Component.text(" » ", NamedTextColor.GRAY))
                .append(Component.text(message, NamedTextColor.WHITE));
    }

    private static Component formatGlobal(String message) {
        return PREFIX
                .append(Component.text("(global) ", NamedTextColor.GRAY).decorate(TextDecoration.ITALIC))
                .append(Component.text("CONSOLE", NamedTextColor.GOLD))
                .append(Component.text(" » ", NamedTextColor.GRAY))
                .append(Component.text(message, NamedTextColor.WHITE));
    }
}
