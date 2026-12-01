package onl.tesseract.tesseractVelocity.controller.listener.admin;

import com.velocitypowered.api.event.ResultedEvent;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.LoginEvent;
import com.velocitypowered.api.event.player.ServerPreConnectEvent;
import com.velocitypowered.api.proxy.Player;
import onl.tesseract.tesseractVelocity.domain.admin.Ban;
import onl.tesseract.tesseractVelocity.service.admin.AdminService;

import static onl.tesseract.tesseractVelocity.domain.admin.BanMessage.buildBanMessage;

public final class BanListener {
    private final AdminService adminService;

    public BanListener(AdminService adminService) {
        this.adminService = adminService;
    }

    @Subscribe
    public void onLogin(LoginEvent event) {
        System.out.println(">>> LoginEvent capté pour " + event.getPlayer().getUsername());
        Player player = event.getPlayer();

        Ban ban = adminService.getActiveBan(player, null);

        if (ban != null) {
            event.setResult(ResultedEvent.ComponentResult.denied(buildBanMessage(ban)));
        }
    }

    @Subscribe
    public void onServerPreConnect(ServerPreConnectEvent event) {
        System.out.println(">>> LoginEvent capté pour " + event.getPlayer().getUsername());
        Player player = event.getPlayer();
        Ban ban = adminService.getActiveBan(player, event.getOriginalServer().getServerInfo().getName());
        if (ban == null) return;

        // Ban global, ou première connexion sans serveur de repli : on déconnecte du proxy.
        if (ban.getServer() == null || player.getCurrentServer().isEmpty()) {
            player.disconnect(buildBanMessage(ban));
            return;
        }
        // Ban local : on refuse seulement ce serveur, le joueur reste où il est.
        event.setResult(ServerPreConnectEvent.ServerResult.denied());
        player.sendMessage(buildBanMessage(ban));
    }
}
