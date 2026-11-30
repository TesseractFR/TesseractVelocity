package onl.tesseract.tesseractVelocity.utils;

import java.util.UUID;

public final class UUIDUtil {
    private UUIDUtil() {
    }

    public static UUID fromStringOrFix(String uuid) throws IllegalArgumentException {
        try {
            return UUID.fromString(uuid); // Si déjà formaté.
        } catch (IllegalArgumentException e) {
            // Ajout automatique des tirets sur les UUID non formatés
            if (uuid.length() == 32) {
                return UUID.fromString(
                        uuid.substring(0, 8) + "-" + uuid.substring(8, 12) + "-" + uuid.substring(12, 16) + "-"
                                + uuid.substring(16, 20) + "-" + uuid.substring(20)
                );
            } else {
                throw e; // Exception pour non-conformité à une structure UUID
            }
        }
    }

    public static String uuidToString(UUID uuid) {
        return uuid.toString().replace("-", "");
    }
}
