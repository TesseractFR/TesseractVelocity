package onl.tesseract.tesseractVelocity.domain.vote;

import onl.tesseract.tesseractVelocity.domain.player.PlayerId;
import onl.tesseract.tesseractVelocity.repository.vote.entity.VoteEntity;

import java.time.Instant;

public record Vote(PlayerId playerId, Instant date, VoteSite service) {
    public VoteEntity toEntity() {
        return new VoteEntity(playerId.value(), date, service.toEntity());
    }
}
