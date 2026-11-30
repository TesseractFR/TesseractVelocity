package onl.tesseract.tesseractVelocity.service.admin;

import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.ServerConnection;
import net.kyori.adventure.text.Component;
import onl.tesseract.tesseractVelocity.config.Config;
import onl.tesseract.tesseractVelocity.domain.admin.Ban;
import onl.tesseract.tesseractVelocity.domain.admin.BanTarget;
import onl.tesseract.tesseractVelocity.domain.admin.Mute;
import onl.tesseract.tesseractVelocity.domain.admin.PlayerInfo;
import onl.tesseract.tesseractVelocity.domain.admin.Sanctions;
import onl.tesseract.tesseractVelocity.domain.admin.cache.CachedMute;
import onl.tesseract.tesseractVelocity.repository.admin.AdminRepository;
import onl.tesseract.tesseractVelocity.repository.admin.entity.PlayerEntity;

import java.net.InetSocketAddress;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

public final class AdminService {

    private final AdminRepository adminRepository;
    private final ProxyServer server;

    private final Map<String, CachedMute> cachedMutes = new LinkedHashMap<>();

    public AdminService(AdminRepository adminRepository, ProxyServer server) {
        this.adminRepository = adminRepository;
        this.server = server;
    }

    public AdminRepository getAdminRepository() {
        return adminRepository;
    }

    public Map<String, CachedMute> getCachedMutes() {
        return cachedMutes;
    }

    private void notifyStaff(Component message) {
        if (!Config.getBroadcastStaff()) return;
        server.getAllPlayers().forEach(p -> {
            if (p.hasPermission("tesseract.admin.notify")) {
                p.sendMessage(message);
            }
        });
    }

    public Mute getActiveMute(Player player, String server) {
        String ip = ((InetSocketAddress) player.getRemoteAddress()).getAddress().getHostAddress();
        return getActiveMute(player.getUniqueId(), ip, server);
    }

    public Mute getActiveMute(UUID playeruuid, String ip, String server) {
        String key = playeruuid != null ? playeruuid.toString() : Objects.requireNonNull(ip);
        CachedMute cachedMute = cachedMutes.get(key);
        if (cachedMute != null && cachedMute.isValid()) return cachedMute.mute();
        Mute mute = adminRepository.getActiveMute(playeruuid, ip, server);
        cachedMutes.put(key, new CachedMute(Instant.now().plusSeconds(60 * 60), mute));
        return mute;
    }

    public Ban getActiveBan(Player player, String server) {
        String ip = ((InetSocketAddress) player.getRemoteAddress()).getAddress().getHostAddress();
        return getActiveBan(player.getUniqueId(), ip, server);
    }

    public Ban getActiveBan(UUID playeruuid, String ip, String server) {
        return adminRepository.getActiveBan(playeruuid, ip, server);
    }

    private static UUID uuidOf(BanTarget target) {
        return target instanceof BanTarget.Player p ? p.playerUUID() : null;
    }

    private static String ipOf(BanTarget target) {
        return target instanceof BanTarget.Ip i ? i.address() : null;
    }

    private static String orConsole(String staff) {
        return staff != null ? staff : "Console";
    }

    private static String who(UUID playerUUID, String ip) {
        return playerUUID != null ? playerUUID.toString() : (ip != null ? ip : "?");
    }

    public boolean mute(
            BanTarget target,
            String reason,
            String server,
            Duration duration,
            String staff
    ) {
        UUID playerUUID = uuidOf(target);
        String ip = ipOf(target);

        // Vérifier si le joueur est déjà muté
        if (playerUUID != null && adminRepository.isPlayerMuted(playerUUID)) return false;

        Mute mute = new Mute(
                null,
                playerUUID != null ? playerUUID.toString() : null,
                ip,
                orConsole(staff),
                reason,
                server,
                Instant.now(),
                duration != null ? Instant.now().plus(duration) : null,
                true,
                null,
                null,
                null
        );
        boolean ok = adminRepository.insertMute(mute);
        if (ok) {
            String scope = server == null ? "global" : "serveur " + server;
            String temp = duration != null ? " temporaire (" + formatDuration(duration) + ")" : "";
            String who = who(playerUUID, ip);
            notifyStaff(Component.text("§d[STAFF] §fMute" + temp + " §7| §b" + who + " §7| §f" + scope + " §7| Raison: §f" + reason + " §7| Par: §f" + orConsole(staff)));
        }
        cachedMutes.clear();
        return ok;
    }

    public boolean ban(
            BanTarget target,
            String reason,
            String server,
            Duration duration,
            String staff
    ) {
        UUID playerUUID = uuidOf(target);
        String ip = ipOf(target);
        if (adminRepository.getActiveBan(playerUUID, ip, server) != null) return false;

        Ban ban = new Ban(
                null,
                playerUUID,
                ip,
                orConsole(staff), // Ou tu passes un staff dynamique (CommandSource.name ?)
                reason,
                server,
                Instant.now(),
                duration != null ? Instant.now().plus(duration) : null,
                true, // Ban actif
                null,
                null,
                null
        );

        boolean success = adminRepository.insertBan(ban);

        if (success) {
            // Créer le message de ban
            Component banMessage = createBanMessage(reason, server, duration, staff);

            switch (target) {
                // Si c'est un joueur spécifique qui est banni
                case BanTarget.Player p -> this.server.getPlayer(p.playerUUID()).ifPresent(it -> it.disconnect(banMessage));
                // Si c'est une IP qui est bannie : kick tous les joueurs connectés avec cette IP
                case BanTarget.Ip i -> kickAllPlayersWithIp(ip, banMessage, server);
            }
            String scope = server == null ? "global" : "serveur " + server;
            String temp = duration != null ? " temporaire (" + formatDuration(duration) + ")" : "";
            String who = who(playerUUID, ip);
            notifyStaff(Component.text("§d[STAFF] §fBan" + temp + " §7| §b" + who + " §7| §f" + scope + " §7| Raison: §f" + reason + " §7| Par: §f" + orConsole(staff)));
        }

        return success;
    }

    public boolean unban(
            BanTarget target,
            String reason,
            String server,
            String staff
    ) {
        UUID playerUUID = uuidOf(target);
        String ip = ipOf(target);

        Ban activeBan = adminRepository.getActiveBan(playerUUID, ip, server);
        if (activeBan == null) return false;

        activeBan.setState(false);
        activeBan.setUnbanreason(reason);
        activeBan.setUnbanstaff(orConsole(staff));
        activeBan.setUnbandate(Instant.now());

        boolean ok = adminRepository.updateBan(activeBan);
        if (ok) {
            String scope = server == null ? "global" : "serveur " + server;
            String who = who(playerUUID, ip);
            notifyStaff(Component.text("§d[STAFF] §aUnban §7| §b" + who + " §7| §f" + scope + " §7| Raison: §f" + (reason != null ? reason : "-") + " §7| Par: §f" + orConsole(staff)));
        }
        return ok;
    }

    public PlayerInfo getPlayerInfo(String playerName) {
        return adminRepository.findPlayerByName(playerName);
    }

    public boolean isMuted(UUID playerUUID) {
        return adminRepository.isPlayerMuted(playerUUID);
    }

    public Sanctions countTotalSanctions(UUID playerUUID) {
        return adminRepository.countTotalSanctions(playerUUID);
    }

    public Sanctions countActiveSanctionsByIp(String ipAddress) {
        return adminRepository.countSanctionsForIp(ipAddress);
    }

    public List<PlayerInfo> getPlayersByIp(String ipAddress) {
        return adminRepository.findPlayersByIp(ipAddress);
    }

    public boolean unmute(BanTarget target, String reason, String server, String staff) {
        UUID playerUUID = uuidOf(target);
        String ip = ipOf(target);
        Mute activeMute = adminRepository.getActiveMute(playerUUID, ip, server);
        if (activeMute == null) return false;
        activeMute.setMuteState(false);
        activeMute.setMuteUnmutereason(reason);
        activeMute.setMuteUnmutestaff(orConsole(staff));
        activeMute.setMuteUnmutedate(Instant.now());
        boolean ok = adminRepository.updateMute(activeMute);
        if (ok) {
            String scope = server == null ? "global" : "serveur " + server;
            String who = who(playerUUID, ip);
            notifyStaff(Component.text("§d[STAFF] §aUnmute §7| §b" + who + " §7| §f" + scope + " §7| Raison: §f" + (reason != null ? reason : "-") + " §7| Par: §f" + orConsole(staff)));
        }
        return ok;
    }

    public List<Ban> listActiveBans(String server) {
        return adminRepository.listActiveBans(server);
    }

    public List<Mute> listActiveMutes(String server) {
        return adminRepository.listActiveMutes(server);
    }

    public History getHistory(UUID uuid, String ip) {
        List<Ban> bans = adminRepository.findBansByUuidOrIp(uuid, ip);
        List<Mute> mutes = adminRepository.findMutesByUuidOrIp(uuid, ip);
        return new History(bans, mutes);
    }

    public boolean kick(BanTarget target, String reason, String server, String staff) {
        String kickServer = server != null ? server : "(global)";
        return switch (target) {
            case BanTarget.Player p -> {
                UUID uuid = p.playerUUID();
                boolean ok = adminRepository.insertKick(uuid, orConsole(staff), reason, kickServer);
                if (ok) {
                    this.server.getPlayer(p.playerUUID()).ifPresent(it -> {
                        it.disconnect(Component.text("§cExpulsé: " + (reason != null ? reason : "Aucune raison")));
                        notifyStaff(Component.text("§d[STAFF] §eKick §7| §b" + uuid + " §7| §f" + kickServer + " §7| Raison: §f" + (reason != null ? reason : "-") + " §7| Par: §f" + orConsole(staff)));
                    });
                }
                yield ok;
            }
            case BanTarget.Ip i -> {
                // Kick all players matching IP and log per player
                List<Player> players;
                if (server != null) {
                    players = this.server.getAllPlayers().stream().filter(p -> {
                        String ipAddr = ((InetSocketAddress) p.getRemoteAddress()).getAddress().getHostAddress();
                        boolean onServer = Objects.equals(currentServerName(p), server);
                        return ipAddr.equals(i.address()) && onServer;
                    }).collect(Collectors.toList());
                } else {
                    players = this.server.getAllPlayers().stream().filter(p -> {
                        String ipAddr = ((InetSocketAddress) p.getRemoteAddress()).getAddress().getHostAddress();
                        return ipAddr.equals(i.address());
                    }).collect(Collectors.toList());
                }
                boolean any = false;
                for (Player p : players) {
                    boolean ok = adminRepository.insertKick(p.getUniqueId(), orConsole(staff), reason, kickServer);
                    if (ok) {
                        p.disconnect(Component.text("§cExpulsé: " + (reason != null ? reason : "Aucune raison")));
                        any = true;
                    }
                }
                yield any;
            }
        };
    }

    private static String currentServerName(Player player) {
        return player.getCurrentServer().map(ServerConnection::getServerInfo).map(info -> info.getName()).orElse(null);
    }

    private Component createBanMessage(String reason, String server, Duration duration, String staff) {
        String durationText = duration != null ? " pour " + formatDuration(duration) : "";
        String scopeText = server == null ? "globalement" : "du serveur " + server;

        return Component.text("§cVous avez été banni " + scopeText + durationText + "\n§cRaison: " + reason + "\n§cPar: " + orConsole(staff));
    }

    private void kickAllPlayersWithIp(String ip, Component banMessage, String serverName) {
        if (ip == null) return;

        server.getAllPlayers().forEach(player -> {
            String playerIp = ((InetSocketAddress) player.getRemoteAddress()).getAddress().getHostAddress();
            boolean onTargetServer = serverName == null || Objects.equals(currentServerName(player), serverName);

            if (playerIp.equals(ip) && onTargetServer) {
                player.disconnect(banMessage);
            }
        });
    }

    private String formatDuration(Duration duration) {
        if (duration.toDays() >= 30) return (duration.toDays() / 30) + " mois";
        if (duration.toDays() >= 1) return duration.toDays() + " jours";
        if (duration.toHours() >= 1) return duration.toHours() + " heures";
        if (duration.toMinutes() >= 1) return duration.toMinutes() + " minutes";
        return duration.getSeconds() + " secondes";
    }

    public PlayerInfo getPlayerInfo(UUID uuid) {
        PlayerEntity entity = adminRepository.findPlayerByUuid(uuid);
        return entity != null ? entity.toModel() : null;
    }

    public void updatePlayer(PlayerInfo playerInfo) {
        adminRepository.updatePlayer(PlayerEntity.fromModel(playerInfo));
    }

    public List<PlayerInfo> getPlayers() {
        return getPlayers(null);
    }

    public List<PlayerInfo> getPlayers(String prefix) {
        return adminRepository.getAllPlayers(prefix);
    }
}
