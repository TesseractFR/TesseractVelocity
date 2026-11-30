package onl.tesseract.tesseractVelocity.repository.admin.entity;

import jakarta.persistence.Cacheable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import onl.tesseract.tesseractVelocity.domain.admin.PlayerInfo;
import org.hibernate.annotations.ColumnDefault;

import java.time.Instant;
import java.util.Objects;

import static onl.tesseract.tesseractVelocity.utils.UUIDUtil.fromStringOrFix;
import static onl.tesseract.tesseractVelocity.utils.UUIDUtil.uuidToString;

@Entity
@Table(name = "t_admin_players")
@Cacheable
public final class PlayerEntity {
    @Column(name = "name", nullable = false, length = 30)
    private String batPlayer = "";

    @Id
    @Column(name = "uuid", nullable = false, length = 32)
    private String uuid = "";

    @Column(name = "lastip", nullable = false, length = 50)
    private String lastip = "";

    @Column(name = "firstlogin")
    private Instant firstlogin = Instant.now();

    @ColumnDefault("current_timestamp()")
    @Column(name = "lastlogin", nullable = false)
    private Instant lastlogin = Instant.now();

    public PlayerEntity() {
    }

    public PlayerEntity(String batPlayer, String uuid, String lastip, Instant firstlogin, Instant lastlogin) {
        this.batPlayer = batPlayer;
        this.uuid = uuid;
        this.lastip = lastip;
        this.firstlogin = firstlogin;
        this.lastlogin = lastlogin;
    }

    public PlayerInfo toModel() {
        return new PlayerInfo(fromStringOrFix(uuid), batPlayer, lastip, firstlogin, lastlogin);
    }

    public static PlayerEntity fromModel(PlayerInfo info) {
        return new PlayerEntity(info.getName(), uuidToString(info.getUuid()), info.getLastIp(), info.getFirstJoin(),
                info.getLastSeen());
    }

    public String getBatPlayer() { return batPlayer; }
    public void setBatPlayer(String batPlayer) { this.batPlayer = batPlayer; }
    public String getUuid() { return uuid; }
    public void setUuid(String uuid) { this.uuid = uuid; }
    public String getLastip() { return lastip; }
    public void setLastip(String lastip) { this.lastip = lastip; }
    public Instant getFirstlogin() { return firstlogin; }
    public void setFirstlogin(Instant firstlogin) { this.firstlogin = firstlogin; }
    public Instant getLastlogin() { return lastlogin; }
    public void setLastlogin(Instant lastlogin) { this.lastlogin = lastlogin; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PlayerEntity other)) return false;
        return Objects.equals(batPlayer, other.batPlayer) && Objects.equals(uuid, other.uuid)
                && Objects.equals(lastip, other.lastip) && Objects.equals(firstlogin, other.firstlogin)
                && Objects.equals(lastlogin, other.lastlogin);
    }

    @Override
    public int hashCode() {
        return Objects.hash(batPlayer, uuid, lastip, firstlogin, lastlogin);
    }

    @Override
    public String toString() {
        return "PlayerEntity(batPlayer=" + batPlayer + ", uuid=" + uuid + ", lastip=" + lastip
                + ", firstlogin=" + firstlogin + ", lastlogin=" + lastlogin + ")";
    }
}
