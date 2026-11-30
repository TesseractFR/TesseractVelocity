package onl.tesseract.tesseractVelocity.domain.vote;

import onl.tesseract.tesseractVelocity.repository.vote.entity.VoteSiteEntity;

public record VoteSite(String serviceName, String address, int delayMinutes) {
    public VoteSiteEntity toEntity() {
        return new VoteSiteEntity(serviceName, address, delayMinutes);
    }
}
