package onl.tesseract.tesseractVelocity.domain.vote;

import onl.tesseract.tesseractVelocity.repository.vote.entity.VoteBufferEntity;

import java.time.Instant;

public record VoteBuffer(String pseudo, Instant date, VoteSite serviceName) {
    public VoteBufferEntity toEntity() {
        return new VoteBufferEntity(null, pseudo, date, serviceName.toEntity());
    }
}
