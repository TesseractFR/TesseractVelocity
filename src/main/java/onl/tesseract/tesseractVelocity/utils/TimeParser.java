package onl.tesseract.tesseractVelocity.utils;

import java.time.Duration;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class TimeParser {
    private static final Pattern REGEX = Pattern.compile("(\\d+)([a-zA-Z]+)");

    private TimeParser() {
    }

    public static Duration parse(String input) {
        Matcher match = REGEX.matcher(input);
        if (!match.matches()) return null;

        String value = match.group(1);
        String unit = match.group(2);
        long number;
        try {
            number = Long.parseLong(value);
        } catch (NumberFormatException e) {
            return null;
        }

        return switch (unit.toLowerCase(Locale.ROOT)) {
            case "d" -> Duration.ofDays(number);
            case "mo" -> Duration.ofDays(30 * number);
            case "h" -> Duration.ofHours(number);
            case "m", "min" -> Duration.ofMinutes(number);
            case "s" -> Duration.ofSeconds(number);
            default -> null;
        };
    }
}
