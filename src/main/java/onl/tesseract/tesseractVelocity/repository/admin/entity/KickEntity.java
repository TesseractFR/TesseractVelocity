package onl.tesseract.tesseractVelocity.repository.admin.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.ColumnDefault;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "t_admin_kick")
public final class KickEntity {
    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id = null;

    @Column(name = "uuid", nullable = false, length = 100)
    private String uuid = null;

    @Column(name = "staff", nullable = false, length = 30)
    private String kickStaff = null;

    @Column(name = "reason", length = 100)
    private String kickReason = null;

    @Column(name = "server", nullable = false, length = 30)
    private String kickServer = null;

    @ColumnDefault("current_timestamp()")
    @Column(name = "date", nullable = false)
    private Instant kickDate = null;

    public KickEntity() {
    }

    public KickEntity(Integer id, String uuid, String kickStaff, String kickReason, String kickServer, Instant kickDate) {
        this.id = id;
        this.uuid = uuid;
        this.kickStaff = kickStaff;
        this.kickReason = kickReason;
        this.kickServer = kickServer;
        this.kickDate = kickDate;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getUuid() { return uuid; }
    public void setUuid(String uuid) { this.uuid = uuid; }
    public String getKickStaff() { return kickStaff; }
    public void setKickStaff(String kickStaff) { this.kickStaff = kickStaff; }
    public String getKickReason() { return kickReason; }
    public void setKickReason(String kickReason) { this.kickReason = kickReason; }
    public String getKickServer() { return kickServer; }
    public void setKickServer(String kickServer) { this.kickServer = kickServer; }
    public Instant getKickDate() { return kickDate; }
    public void setKickDate(Instant kickDate) { this.kickDate = kickDate; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof KickEntity other)) return false;
        return Objects.equals(id, other.id) && Objects.equals(uuid, other.uuid)
                && Objects.equals(kickStaff, other.kickStaff) && Objects.equals(kickReason, other.kickReason)
                && Objects.equals(kickServer, other.kickServer) && Objects.equals(kickDate, other.kickDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, uuid, kickStaff, kickReason, kickServer, kickDate);
    }

    @Override
    public String toString() {
        return "KickEntity(id=" + id + ", uuid=" + uuid + ", kickStaff=" + kickStaff + ", kickReason=" + kickReason
                + ", kickServer=" + kickServer + ", kickDate=" + kickDate + ")";
    }
}
