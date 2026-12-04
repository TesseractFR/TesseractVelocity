package onl.tesseract.tesseractVelocity.domain.admin.cache;

import onl.tesseract.tesseractVelocity.domain.admin.Mute;

import java.time.Instant;

public record CachedMute(Instant expiration, Mute mute) {
    public boolean isValid() {
        return expiration.isAfter(Instant.now());
    }
}
