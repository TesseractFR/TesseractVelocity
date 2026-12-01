package onl.tesseract.tesseractVelocity.domain.player;

import onl.tesseract.tesseractVelocity.utils.UUIDUtil;

import java.util.Objects;
import java.util.UUID;

/**
 * Identifiant d'un joueur (UUID Minecraft).
 * <p>
 * Toutes les couches manipulent ce value object plutôt qu'un {@link UUID} ou une {@link String} brute.
 * En base, il est toujours stocké au format standard avec tirets ({@link #toString()}).
 */
public record PlayerId(UUID value) {

    public PlayerId {
        Objects.requireNonNull(value, "value");
    }

    public static PlayerId of(UUID value) {
        return new PlayerId(value);
    }

    /**
     * Lit un identifiant au format avec ou sans tirets (anciennes données comprises).
     *
     * @throws IllegalArgumentException si la chaîne n'est pas un UUID valide
     */
    public static PlayerId parse(String value) {
        return new PlayerId(UUIDUtil.fromStringOrFix(value));
    }

    /**
     * Format standard avec tirets (36 caractères), qui est aussi le format stocké en base.
     */
    @Override
    public String toString() {
        return value.toString();
    }
}
