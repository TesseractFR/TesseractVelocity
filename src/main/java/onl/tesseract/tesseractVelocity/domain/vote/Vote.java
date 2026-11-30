package onl.tesseract.tesseractVelocity.domain.vote;

import onl.tesseract.tesseractVelocity.repository.vote.entity.VoteEntity;

import java.time.Instant;
import java.util.UUID;

public record Vote(UUID playerUuid, Instant date, VoteSite service) {
    public VoteEntity toEntity() {
        return new VoteEntity(playerUuid, date, service.toEntity());
    }
}
