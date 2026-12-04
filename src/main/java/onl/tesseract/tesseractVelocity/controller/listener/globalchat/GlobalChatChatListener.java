package onl.tesseract.tesseractVelocity.controller.listener.globalchat;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.player.PlayerChatEvent;
import com.velocitypowered.api.event.player.PlayerChatEvent.ChatResult;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import onl.tesseract.tesseractVelocity.globalchat.GlobalChatManager;

public final class GlobalChatChatListener {
    private final ProxyServer proxy;

    public GlobalChatChatListener(ProxyServer proxy) {
        this.proxy = proxy;
    }

    @Subscribe
    public void onPlayerChat(PlayerChatEvent event) {
        Player player = event.getPlayer();
        if (!GlobalChatManager.isGlobalChatToggled(player)) return;

        String msg = event.getMessage();
        GlobalChatManager.sendGlobalMessage(proxy, player, msg);
        event.setResult(ChatResult.denied());
    }
}
