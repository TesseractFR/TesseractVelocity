package onl.tesseract.tesseractVelocity.repository.vote.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "t_vote")
public class VoteEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private int id = 0;

    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "player_uuid", nullable = false, length = 36)
    private UUID playerUuid = UUID.randomUUID();

    @Column(name = "date", nullable = false)
    private Instant date = Instant.now();

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "service_name", nullable = false)
    private VoteSiteEntity service = new VoteSiteEntity();

    public VoteEntity() {
    }

    public VoteEntity(UUID playerUuid, Instant date, VoteSiteEntity service) {
        this(0, playerUuid, date, service);
    }

    public VoteEntity(int id, UUID playerUuid, Instant date, VoteSiteEntity service) {
        this.id = id;
        this.playerUuid = playerUuid;
        this.date = date;
        this.service = service;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public UUID getPlayerUuid() { return playerUuid; }
    public void setPlayerUuid(UUID playerUuid) { this.playerUuid = playerUuid; }
    public Instant getDate() { return date; }
    public void setDate(Instant date) { this.date = date; }
    public VoteSiteEntity getService() { return service; }
    public void setService(VoteSiteEntity service) { this.service = service; }
}
