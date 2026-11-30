package onl.tesseract.tesseractVelocity.domain.admin;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class PlayerInfo {
    private final UUID uuid;
    private final String name;
    private final String lastIp;
    private final Instant firstJoin;
    private Instant lastSeen;

    public PlayerInfo(UUID uuid, String name, String lastIp, Instant firstJoin, Instant lastSeen) {
        this.uuid = uuid;
        this.name = name;
        this.lastIp = lastIp;
        this.firstJoin = firstJoin;
        this.lastSeen = lastSeen;
    }

    public UUID getUuid() { return uuid; }
    public String getName() { return name; }
    public String getLastIp() { return lastIp; }
    public Instant getFirstJoin() { return firstJoin; }
    public Instant getLastSeen() { return lastSeen; }
    public void setLastSeen(Instant lastSeen) { this.lastSeen = lastSeen; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PlayerInfo other)) return false;
        return Objects.equals(uuid, other.uuid) && Objects.equals(name, other.name)
                && Objects.equals(lastIp, other.lastIp) && Objects.equals(firstJoin, other.firstJoin)
                && Objects.equals(lastSeen, other.lastSeen);
    }

    @Override
    public int hashCode() {
        return Objects.hash(uuid, name, lastIp, firstJoin, lastSeen);
    }

    @Override
    public String toString() {
        return "PlayerInfo(uuid=" + uuid + ", name=" + name + ", lastIp=" + lastIp + ", firstJoin=" + firstJoin
                + ", lastSeen=" + lastSeen + ")";
    }
}
