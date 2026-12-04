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
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.Instant;

@Entity
@Table(name = "t_vote_buffer")
public class VoteBufferEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id = null;

    @Column(name = "pseudo", nullable = false, length = 64)
    private String pseudo = "";

    @ColumnDefault("current_timestamp()")
    @Column(name = "date", nullable = false)
    private Instant date = Instant.now();

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "service_name", nullable = false)
    private VoteSiteEntity serviceName = new VoteSiteEntity();

    public VoteBufferEntity() {
    }

    public VoteBufferEntity(Integer id, String pseudo, Instant date, VoteSiteEntity serviceName) {
        this.id = id;
        this.pseudo = pseudo;
        this.date = date;
        this.serviceName = serviceName;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getPseudo() { return pseudo; }
    public void setPseudo(String pseudo) { this.pseudo = pseudo; }
    public Instant getDate() { return date; }
    public void setDate(Instant date) { this.date = date; }
    public VoteSiteEntity getServiceName() { return serviceName; }
    public void setServiceName(VoteSiteEntity serviceName) { this.serviceName = serviceName; }
}
