package onl.tesseract.tesseractVelocity.utils;

import java.util.regex.Pattern;

public final class IpUtil {
    private static final Pattern IPv4_REGEX = Pattern.compile("^((25[0-5]|2[0-4]\\d|1\\d{2}|[1-9]?\\d)\\.){3}(25[0-5]|2[0-4]\\d|1\\d{2}|[1-9]?\\d)$");

    private IpUtil() {
    }

    public static boolean isValidIPv4(String input) {
        return IPv4_REGEX.matcher(input).matches();
    }
}
