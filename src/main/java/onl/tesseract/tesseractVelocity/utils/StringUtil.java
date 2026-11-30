package onl.tesseract.tesseractVelocity.utils;

/**
 * Reproduit exactement la sémantique Kotlin de {@code isBlank()} / {@code isNullOrBlank()}
 * (espaces au sens de {@link Character#isWhitespace(char)} ou {@link Character#isSpaceChar(char)}).
 */
public final class StringUtil {
    private StringUtil() {
    }

    public static boolean isBlank(CharSequence text) {
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (!Character.isWhitespace(c) && !Character.isSpaceChar(c)) return false;
        }
        return true;
    }

    public static boolean isNullOrBlank(CharSequence text) {
        return text == null || isBlank(text);
    }

    /**
     * Équivalent de {@code startsWith(prefix, ignoreCase = true)} en Kotlin.
     */
    public static boolean startsWithIgnoreCase(String text, String prefix) {
        return text.regionMatches(true, 0, prefix, 0, prefix.length());
    }
}
