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
@Table(name = "t_admin_comments")
public final class CommentEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id = null;

    @Column(name = "entity", nullable = false, length = 100)
    private String entity = null;

    @Column(name = "note", nullable = false)
    private String note = null;

    @Column(name = "type", nullable = false, length = 7)
    private String type = null;

    @Column(name = "staff", nullable = false, length = 30)
    private String staff = null;

    @ColumnDefault("current_timestamp()")
    @Column(name = "date", nullable = false)
    private Instant date = null;

    @Column(name = "notified", nullable = false)
    private Boolean notified = false;

    public CommentEntity() {
    }

    public CommentEntity(Integer id, String entity, String note, String type, String staff, Instant date,
                         Boolean notified) {
        this.id = id;
        this.entity = entity;
        this.note = note;
        this.type = type;
        this.staff = staff;
        this.date = date;
        this.notified = notified;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getEntity() { return entity; }
    public void setEntity(String entity) { this.entity = entity; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getStaff() { return staff; }
    public void setStaff(String staff) { this.staff = staff; }
    public Instant getDate() { return date; }
    public void setDate(Instant date) { this.date = date; }
    public Boolean getNotified() { return notified; }
    public void setNotified(Boolean notified) { this.notified = notified; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CommentEntity other)) return false;
        return Objects.equals(id, other.id) && Objects.equals(entity, other.entity)
                && Objects.equals(note, other.note) && Objects.equals(type, other.type)
                && Objects.equals(staff, other.staff) && Objects.equals(date, other.date)
                && Objects.equals(notified, other.notified);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, entity, note, type, staff, date, notified);
    }

    @Override
    public String toString() {
        return "CommentEntity(id=" + id + ", entity=" + entity + ", note=" + note + ", type=" + type
                + ", staff=" + staff + ", date=" + date + ", notified=" + notified + ")";
    }
}
