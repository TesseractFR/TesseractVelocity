package onl.tesseract.tesseractVelocity.repository.admin.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import onl.tesseract.tesseractVelocity.domain.admin.Mute;
import onl.tesseract.tesseractVelocity.domain.player.PlayerId;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.JdbcTypeCode;

import java.sql.Types;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "t_admin_mute")
public final class MuteEntity {
    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id = null;

    @Column(name = "uuid", length = 36, columnDefinition = "VARCHAR(36)")
    @JdbcTypeCode(Types.VARCHAR)
    private String uuid = null;

    @Column(name = "ip", length = 50)
    private String muteIp = null;

    @Column(name = "staff", nullable = false, length = 30)
    private String muteStaff = null;

    @Column(name = "reason", length = 100)
    private String muteReason = null;

    @Column(name = "server", nullable = false, length = 30)
    private String muteServer = null;

    @ColumnDefault("current_timestamp()")
    @Column(name = "begin", nullable = false)
    private Instant muteBegin = null;

    @Column(name = "end")
    private Instant muteEnd = null;

    @ColumnDefault("1")
    @Column(name = "state", nullable = false)
    private Boolean muteState = false;

    @Column(name = "unmutedate")
    private Instant muteUnmutedate = null;

    @Column(name = "unmutestaff", length = 30)
    private String muteUnmutestaff = null;

    @Column(name = "unmutereason", length = 100)
    private String muteUnmutereason = null;

    public MuteEntity() {
    }

    public MuteEntity(Integer id, String uuid, String muteIp, String muteStaff, String muteReason, String muteServer,
                      Instant muteBegin, Instant muteEnd, Boolean muteState, Instant muteUnmutedate,
                      String muteUnmutestaff, String muteUnmutereason) {
        this.id = id;
        this.uuid = uuid;
        this.muteIp = muteIp;
        this.muteStaff = muteStaff;
        this.muteReason = muteReason;
        this.muteServer = muteServer;
        this.muteBegin = muteBegin;
        this.muteEnd = muteEnd;
        this.muteState = muteState;
        this.muteUnmutedate = muteUnmutedate;
        this.muteUnmutestaff = muteUnmutestaff;
        this.muteUnmutereason = muteUnmutereason;
    }

    public Mute toModel() {
        return new Mute(
                id,
                uuid != null ? PlayerId.parse(uuid) : null,
                muteIp,
                muteStaff,
                muteReason,
                "(global)".equals(this.muteServer) ? null : this.muteServer,
                muteBegin,
                muteEnd,
                muteState,
                muteUnmutedate,
                muteUnmutestaff,
                muteUnmutereason
        );
    }

    public static MuteEntity fromModel(Mute mute) {
        return new MuteEntity(
                mute.getId(),
                // Format historique des mutes : UUID avec tirets.
                mute.getPlayerId() != null ? mute.getPlayerId().toString() : null,
                mute.getMuteIp(),
                mute.getMuteStaff(),
                mute.getMuteReason(),
                mute.getMuteServer() != null ? mute.getMuteServer() : "(global)",
                mute.getMuteBegin(),
                mute.getMuteEnd(),
                mute.getMuteState(),
                mute.getMuteUnmutedate(),
                mute.getMuteUnmutestaff(),
                mute.getMuteUnmutereason()
        );
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getUuid() { return uuid; }
    public void setUuid(String uuid) { this.uuid = uuid; }
    public String getMuteIp() { return muteIp; }
    public void setMuteIp(String muteIp) { this.muteIp = muteIp; }
    public String getMuteStaff() { return muteStaff; }
    public void setMuteStaff(String muteStaff) { this.muteStaff = muteStaff; }
    public String getMuteReason() { return muteReason; }
    public void setMuteReason(String muteReason) { this.muteReason = muteReason; }
    public String getMuteServer() { return muteServer; }
    public void setMuteServer(String muteServer) { this.muteServer = muteServer; }
    public Instant getMuteBegin() { return muteBegin; }
    public void setMuteBegin(Instant muteBegin) { this.muteBegin = muteBegin; }
    public Instant getMuteEnd() { return muteEnd; }
    public void setMuteEnd(Instant muteEnd) { this.muteEnd = muteEnd; }
    public Boolean getMuteState() { return muteState; }
    public void setMuteState(Boolean muteState) { this.muteState = muteState; }
    public Instant getMuteUnmutedate() { return muteUnmutedate; }
    public void setMuteUnmutedate(Instant muteUnmutedate) { this.muteUnmutedate = muteUnmutedate; }
    public String getMuteUnmutestaff() { return muteUnmutestaff; }
    public void setMuteUnmutestaff(String muteUnmutestaff) { this.muteUnmutestaff = muteUnmutestaff; }
    public String getMuteUnmutereason() { return muteUnmutereason; }
    public void setMuteUnmutereason(String muteUnmutereason) { this.muteUnmutereason = muteUnmutereason; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MuteEntity other)) return false;
        return Objects.equals(id, other.id) && Objects.equals(uuid, other.uuid)
                && Objects.equals(muteIp, other.muteIp) && Objects.equals(muteStaff, other.muteStaff)
                && Objects.equals(muteReason, other.muteReason) && Objects.equals(muteServer, other.muteServer)
                && Objects.equals(muteBegin, other.muteBegin) && Objects.equals(muteEnd, other.muteEnd)
                && Objects.equals(muteState, other.muteState)
                && Objects.equals(muteUnmutedate, other.muteUnmutedate)
                && Objects.equals(muteUnmutestaff, other.muteUnmutestaff)
                && Objects.equals(muteUnmutereason, other.muteUnmutereason);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, uuid, muteIp, muteStaff, muteReason, muteServer, muteBegin, muteEnd, muteState,
                muteUnmutedate, muteUnmutestaff, muteUnmutereason);
    }

    @Override
    public String toString() {
        return "MuteEntity(id=" + id + ", uuid=" + uuid + ", muteIp=" + muteIp + ", muteStaff=" + muteStaff
                + ", muteReason=" + muteReason + ", muteServer=" + muteServer + ", muteBegin=" + muteBegin
                + ", muteEnd=" + muteEnd + ", muteState=" + muteState + ", muteUnmutedate=" + muteUnmutedate
                + ", muteUnmutestaff=" + muteUnmutestaff + ", muteUnmutereason=" + muteUnmutereason + ")";
    }
}
