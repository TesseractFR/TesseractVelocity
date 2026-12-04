package onl.tesseract.tesseractVelocity.controller.listener.admin;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.player.PlayerChatEvent;
import com.velocitypowered.api.proxy.Player;
import net.kyori.adventure.text.Component;
import onl.tesseract.tesseractVelocity.domain.admin.Mute;
import onl.tesseract.tesseractVelocity.service.admin.AdminService;

import java.time.Duration;
import java.time.Instant;

public final class ChatListener {
    private final AdminService adminService;

    public ChatListener(AdminService adminService) {
        this.adminService = adminService;
    }

    @Subscribe
    public void onPlayerChat(PlayerChatEvent event) {
        Player player = event.getPlayer();
        if (player.hasPermission("tesseract.admin.mute.bypass")) return;

        String currentServer = player.getCurrentServer().map(it -> it.getServerInfo().getName()).orElse(null);
        Mute mute = adminService.getActiveMute(player, currentServer);
        if (mute == null) return;

        // Build remaining time text if temporary
        String remainingText = "";
        Instant end = mute.getMuteEnd();
        if (end != null) {
            Instant now = Instant.now();
            if (end.isAfter(now)) {
                Duration dur = Duration.between(now, end);
                remainingText = " (" + formatDuration(dur) + " restantes)";
            }
        }

        player.sendMessage(Component.text("§cVous êtes mute" + remainingText + ". Raison: " + (mute.getMuteReason() != null ? mute.getMuteReason() : "-")));
        event.setResult(PlayerChatEvent.ChatResult.denied());
    }

    private String formatDuration(Duration duration) {
        if (duration.toDays() >= 30) return (duration.toDays() / 30) + " mois";
        if (duration.toDays() >= 1) return duration.toDays() + " jours";
        if (duration.toHours() >= 1) return duration.toHours() + " heures";
        if (duration.toMinutes() >= 1) return duration.toMinutes() + " minutes";
        return duration.getSeconds() + " secondes";
    }
}
