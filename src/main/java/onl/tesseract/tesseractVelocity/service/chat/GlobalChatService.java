package onl.tesseract.tesseractVelocity.service.chat;

import com.velocitypowered.api.proxy.Player;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import onl.tesseract.tesseractVelocity.TesseractVelocity;
import onl.tesseract.tesseractVelocity.domain.player.PlayerId;

import java.util.HashSet;

public final class GlobalChatService {
    private final TesseractVelocity plugin;
    private final HashSet<PlayerId> enabledGlobalChats = new HashSet<>();

    public GlobalChatService(TesseractVelocity plugin) {
        this.plugin = plugin;
    }

    public TesseractVelocity getPlugin() {
        return plugin;
    }

    private Component getGlobalChatPrefix() {
        return Component.text("[", NamedTextColor.DARK_PURPLE, TextDecoration.BOLD)
                .append(Component.text("Global", NamedTextColor.LIGHT_PURPLE))
                .append(Component.text("] ", NamedTextColor.DARK_PURPLE, TextDecoration.BOLD));
    }

    public void sendGlobalMessage(Player player, String message) {
        // NB : comme dans la version Kotlin d'origine, le paramètre de la lambda masquait `player` :
        // le serveur et le pseudo affichés sont ceux du destinataire. Comportement conservé à l'identique.
        plugin.getServer().getAllPlayers().forEach(recipient -> recipient.sendMessage(
                getGlobalChatPrefix()
                        .append(Component.text("(", NamedTextColor.GRAY, TextDecoration.ITALIC))
                        .append(Component.text(recipient.getCurrentServer().get().getServerInfo().getName()))
                        .append(Component.text(") "))
                        .append(Component.text(recipient.getUsername(), NamedTextColor.DARK_AQUA))
                        .append(Component.text(" » ", NamedTextColor.GRAY))
                        .append(Component.text(message, NamedTextColor.WHITE))
        ));
    }

    public void sendGlobalMessage(String message) {
        plugin.getServer().getAllPlayers().forEach(player -> player.sendMessage(
                getGlobalChatPrefix()
                        .append(Component.text("(global)", NamedTextColor.GRAY, TextDecoration.ITALIC))
                        .append(Component.text("CONSOLE", NamedTextColor.DARK_AQUA))
                        .append(Component.text(" » ", NamedTextColor.GRAY))
                        .append(Component.text(message, NamedTextColor.WHITE))
        ));
    }

    public boolean toggleGlobalChat(Player player) {
        if (enabledGlobalChats.contains(PlayerId.of(player.getUniqueId()))) {
            enabledGlobalChats.remove(PlayerId.of(player.getUniqueId()));
            return false;
        }
        return enabledGlobalChats.add(PlayerId.of(player.getUniqueId()));
    }

    public boolean isGlobalChatToggled(Player player) {
        return enabledGlobalChats.contains(PlayerId.of(player.getUniqueId()));
    }
}
