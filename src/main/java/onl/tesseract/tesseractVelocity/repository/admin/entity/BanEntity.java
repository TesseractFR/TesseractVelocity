package onl.tesseract.tesseractVelocity.repository.admin.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import onl.tesseract.tesseractVelocity.domain.admin.Ban;
import onl.tesseract.tesseractVelocity.utils.UUIDUtil;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.JdbcTypeCode;

import java.sql.Types;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "t_admin_ban")
public final class BanEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id = null;

    @Column(name = "uuid", length = 36, columnDefinition = "VARCHAR(36)")
    @JdbcTypeCode(Types.VARCHAR)
    private String uuid = null;

    @Column(name = "ip", length = 50)
    private String ip = null;

    @Column(name = "staff", nullable = false, length = 30)
    private String staff = null;

    @Column(name = "reason", length = 100)
    private String reason = null;

    @Column(name = "server", nullable = false, length = 30)
    private String server = null;

    @ColumnDefault("current_timestamp()")
    @Column(name = "begin", nullable = false)
    private Instant begin = null;

    @Column(name = "end")
    private Instant end = null;

    @ColumnDefault("1")
    @Column(name = "state", nullable = false)
    private Boolean state = false;

    @Column(name = "unbandate")
    private Instant unbandate = null;

    @Column(name = "unbanstaff", length = 30)
    private String unbanstaff = null;

    @Column(name = "unbanreason", length = 100)
    private String unbanreason = null;

    public BanEntity() {
    }

    public BanEntity(Integer id, String uuid, String ip, String staff, String reason, String server, Instant begin,
                     Instant end, Boolean state, Instant unbandate, String unbanstaff, String unbanreason) {
        this.id = id;
        this.uuid = uuid;
        this.ip = ip;
        this.staff = staff;
        this.reason = reason;
        this.server = server;
        this.begin = begin;
        this.end = end;
        this.state = state;
        this.unbandate = unbandate;
        this.unbanstaff = unbanstaff;
        this.unbanreason = unbanreason;
    }

    public Ban toModel() {
        return new Ban(
                id,
                uuid != null ? UUIDUtil.fromStringOrFix(uuid) : null,
                ip,
                staff,
                reason,
                "(global)".equals(this.server) ? null : this.server,
                begin,
                end,
                state,
                unbandate,
                unbanstaff,
                unbanreason);
    }

    public static BanEntity fromModel(Ban ban) {
        return new BanEntity(
                ban.getId(),
                ban.getUuid() != null ? UUIDUtil.uuidToString(ban.getUuid()) : null,
                ban.getIp(),
                ban.getStaff(),
                ban.getReason(),
                ban.getServer() != null ? ban.getServer() : "(global)",
                ban.getBegin(),
                ban.getEnd(),
                ban.getState(),
                ban.getUnbandate(),
                ban.getUnbanstaff(),
                ban.getUnbanreason());
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getUuid() { return uuid; }
    public void setUuid(String uuid) { this.uuid = uuid; }
    public String getIp() { return ip; }
    public void setIp(String ip) { this.ip = ip; }
    public String getStaff() { return staff; }
    public void setStaff(String staff) { this.staff = staff; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getServer() { return server; }
    public void setServer(String server) { this.server = server; }
    public Instant getBegin() { return begin; }
    public void setBegin(Instant begin) { this.begin = begin; }
    public Instant getEnd() { return end; }
    public void setEnd(Instant end) { this.end = end; }
    public Boolean getState() { return state; }
    public void setState(Boolean state) { this.state = state; }
    public Instant getUnbandate() { return unbandate; }
    public void setUnbandate(Instant unbandate) { this.unbandate = unbandate; }
    public String getUnbanstaff() { return unbanstaff; }
    public void setUnbanstaff(String unbanstaff) { this.unbanstaff = unbanstaff; }
    public String getUnbanreason() { return unbanreason; }
    public void setUnbanreason(String unbanreason) { this.unbanreason = unbanreason; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BanEntity other)) return false;
        return Objects.equals(id, other.id) && Objects.equals(uuid, other.uuid) && Objects.equals(ip, other.ip)
                && Objects.equals(staff, other.staff) && Objects.equals(reason, other.reason)
                && Objects.equals(server, other.server) && Objects.equals(begin, other.begin)
                && Objects.equals(end, other.end) && Objects.equals(state, other.state)
                && Objects.equals(unbandate, other.unbandate) && Objects.equals(unbanstaff, other.unbanstaff)
                && Objects.equals(unbanreason, other.unbanreason);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, uuid, ip, staff, reason, server, begin, end, state, unbandate, unbanstaff, unbanreason);
    }

    @Override
    public String toString() {
        return "BanEntity(id=" + id + ", uuid=" + uuid + ", ip=" + ip + ", staff=" + staff + ", reason=" + reason
                + ", server=" + server + ", begin=" + begin + ", end=" + end + ", state=" + state
                + ", unbandate=" + unbandate + ", unbanstaff=" + unbanstaff + ", unbanreason=" + unbanreason + ")";
    }
}
