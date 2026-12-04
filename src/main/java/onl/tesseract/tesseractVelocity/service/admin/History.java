package onl.tesseract.tesseractVelocity.service.admin;

import onl.tesseract.tesseractVelocity.domain.admin.Ban;
import onl.tesseract.tesseractVelocity.domain.admin.Mute;

import java.util.List;

/**
 * Remplace le {@code Pair<List<Ban>, List<Mute>>} Kotlin renvoyé par {@link AdminService#getHistory}.
 */
public record History(List<Ban> bans, List<Mute> mutes) {
}
