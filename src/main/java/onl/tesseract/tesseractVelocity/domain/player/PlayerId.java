package onl.tesseract.tesseractVelocity.domain.player;

import onl.tesseract.tesseractVelocity.utils.UUIDUtil;

import java.util.Objects;
import java.util.UUID;

/**
 * Identifiant d'un joueur (UUID Minecraft).
 * <p>
 * Toutes les couches manipulent ce value object plutôt qu'un {@link UUID} ou une {@link String} brute,
 * pour que la conversion vers le format stocké en base soit faite à un seul endroit.
 */
public record PlayerId(UUID value) {

    public PlayerId {
        Objects.requireNonNull(value, "value");
    }

    public static PlayerId of(UUID value) {
        return new PlayerId(value);
    }

    /**
     * Lit un identifiant au format avec ou sans tirets.
     *
     * @throws IllegalArgumentException si la chaîne n'est pas un UUID valide
     */
    public static PlayerId parse(String value) {
        return new PlayerId(UUIDUtil.fromStringOrFix(value));
    }

    /**
     * Format sans tirets (32 caractères), utilisé par les tables d'administration.
     */
    public String compact() {
        return UUIDUtil.uuidToString(value);
    }

    /**
     * Format standard avec tirets (36 caractères).
     */
    @Override
    public String toString() {
        return value.toString();
    }
}
