package onl.tesseract.tesseractVelocity.controller.listener.admin;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.LoginEvent;
import com.velocitypowered.api.proxy.Player;
import onl.tesseract.tesseractVelocity.domain.admin.PlayerInfo;
import onl.tesseract.tesseractVelocity.domain.player.PlayerId;
import onl.tesseract.tesseractVelocity.service.admin.AdminService;

import java.net.InetSocketAddress;
import java.time.Instant;

public final class PlayerListener {
    private final AdminService adminService;

    public PlayerListener(AdminService adminService) {
        this.adminService = adminService;
    }

    @Subscribe
    public void onLogin(LoginEvent event) {
        System.out.println(">>> LoginEvent capté pour " + event.getPlayer().getUsername());
        Player player = event.getPlayer();

        PlayerInfo playerInfo = adminService.getPlayerInfo(PlayerId.of(player.getUniqueId()));
        String ip = ((InetSocketAddress) player.getRemoteAddress()).getAddress().getHostAddress();
        if (playerInfo == null) {
            playerInfo = new PlayerInfo(PlayerId.of(player.getUniqueId()), player.getUsername(), ip, Instant.now(), Instant.now());
        }
        playerInfo.setLastSeen(Instant.now());
        adminService.updatePlayer(playerInfo);
    }
}
