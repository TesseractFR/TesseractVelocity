package onl.tesseract.tesseractVelocity.controller.listener.staffchat;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.player.PlayerChatEvent;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import onl.tesseract.tesseractVelocity.staffchat.StaffChatManager;

public final class StaffChatChatListener {
    private final ProxyServer proxy;

    public StaffChatChatListener(ProxyServer proxy) {
        this.proxy = proxy;
    }

    @Subscribe
    public void onPlayerChat(PlayerChatEvent event) {
        Player player = event.getPlayer();

        boolean staffToggled = StaffChatManager.isChatToggled(player);
        boolean globalToggled = StaffChatManager.isGlobalChatToggled(player);
        if (!staffToggled && !globalToggled) return;

        String msg = event.getMessage();

        if (globalToggled) {
            StaffChatManager.sendGlobalStaffMessage(proxy, player, msg);
        } else if (staffToggled) {
            StaffChatManager.sendStaffMessage(proxy, player, msg);
        }

        event.setResult(PlayerChatEvent.ChatResult.denied());
    }
}
