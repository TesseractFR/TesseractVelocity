package onl.tesseract.tesseractVelocity.config;

import com.moandjiezana.toml.Toml;

import java.io.File;

public final class Config {
    private static DatabaseConfig dbAdmin;
    private static boolean broadcastStaff = true;

    private Config() {
    }

    public static DatabaseConfig getDbAdmin() {
        if (dbAdmin == null) throw new IllegalStateException("dbAdmin has not been initialized");
        return dbAdmin;
    }

    public static void setDbAdmin(DatabaseConfig value) {
        dbAdmin = value;
    }

    public static boolean getBroadcastStaff() {
        return broadcastStaff;
    }

    public static void setBroadcastStaff(boolean value) {
        broadcastStaff = value;
    }

    public static void load() {
        File configFile = new File("plugins/tesseract", "config.toml");

        if (!configFile.exists()) throw new IllegalStateException("Check failed.");

        Toml toml = new Toml().read(configFile);

        dbAdmin = new DatabaseConfig(
                required(toml.getString("database_url"), "database url is missing"),
                required(toml.getString("database_user"), "user is missing"),
                required(toml.getString("database_password"), "password is missing"),
                required(toml.getString("database_dialect"), "dialect is missing"),
                required(toml.getString("database_driver"), "driver is missing")
        );
        // Optionnel: broadcast des notifications staff (true par défaut)
        Boolean broadcast = toml.getBoolean("broadcast_staff");
        broadcastStaff = broadcast != null ? broadcast : true;
    }

    private static String required(String value, String message) {
        if (value == null) throw new IllegalStateException(message);
        return value;
    }
}
