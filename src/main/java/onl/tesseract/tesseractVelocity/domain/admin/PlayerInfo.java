package onl.tesseract.tesseractVelocity.domain.admin;

import onl.tesseract.tesseractVelocity.domain.player.PlayerId;

import java.time.Instant;
import java.util.Objects;

public final class PlayerInfo {
    private final PlayerId playerId;
    private final String name;
    private final String lastIp;
    private final Instant firstJoin;
    private Instant lastSeen;

    public PlayerInfo(PlayerId playerId, String name, String lastIp, Instant firstJoin, Instant lastSeen) {
        this.playerId = playerId;
        this.name = name;
        this.lastIp = lastIp;
        this.firstJoin = firstJoin;
        this.lastSeen = lastSeen;
    }

    public PlayerId getPlayerId() { return playerId; }
    public String getName() { return name; }
    public String getLastIp() { return lastIp; }
    public Instant getFirstJoin() { return firstJoin; }
    public Instant getLastSeen() { return lastSeen; }
    public void setLastSeen(Instant lastSeen) { this.lastSeen = lastSeen; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PlayerInfo other)) return false;
        return Objects.equals(playerId, other.playerId) && Objects.equals(name, other.name)
                && Objects.equals(lastIp, other.lastIp) && Objects.equals(firstJoin, other.firstJoin)
                && Objects.equals(lastSeen, other.lastSeen);
    }

    @Override
    public int hashCode() {
        return Objects.hash(playerId, name, lastIp, firstJoin, lastSeen);
    }

    @Override
    public String toString() {
        return "PlayerInfo(playerId=" + playerId + ", name=" + name + ", lastIp=" + lastIp + ", firstJoin=" + firstJoin
                + ", lastSeen=" + lastSeen + ")";
    }
}
