package onl.tesseract.tesseractVelocity.repository.vote.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.ColumnDefault;

@Entity
@Table(name = "t_vote_points")
public class VotePointEntity {
    @Id
    @Column(name = "player_uuid", nullable = false, length = 36)
    private String playerUuid = null;

    @ColumnDefault("0")
    @Column(name = "amount")
    private Integer amount = null;

    public String getPlayerUuid() { return playerUuid; }
    public void setPlayerUuid(String playerUuid) { this.playerUuid = playerUuid; }
    public Integer getAmount() { return amount; }
    public void setAmount(Integer amount) { this.amount = amount; }
}
