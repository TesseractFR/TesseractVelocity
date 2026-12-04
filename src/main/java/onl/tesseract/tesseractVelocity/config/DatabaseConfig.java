package onl.tesseract.tesseractVelocity.config;

public record DatabaseConfig(
        String url,
        String user,
        String password,
        String dialect,
        String driver
) {
}
