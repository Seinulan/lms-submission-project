package cc.ku.ict.lms.config;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;

public class DatabaseConfig {

    private static final List<Path> LOCATIONS = List.of(
            Path.of("database.properties"),
            Path.of("java-app", "database.properties"));

    private final Properties properties;

    private DatabaseConfig(Properties properties) {
        this.properties = properties;
    }

    public static DatabaseConfig load() {
        Properties properties = new Properties();
        for (Path location : LOCATIONS) {
            if (Files.exists(location)) {
                try (Reader reader = Files.newBufferedReader(location, StandardCharsets.UTF_8)) {
                    properties.load(reader);
                    System.out.println("Settings loaded from " + location.toAbsolutePath());
                } catch (IOException e) {
                    System.out.println("Could not read " + location + ": " + e.getMessage());
                }
                return new DatabaseConfig(properties);
            }
        }
        System.out.println("database.properties not found, default settings are used.");
        return new DatabaseConfig(properties);
    }

    public String getPostgresUrl() {
        return properties.getProperty("postgres.url", "jdbc:postgresql://localhost:5432/lms");
    }

    public String getPostgresUser() {
        return properties.getProperty("postgres.user", "lectureuser");
    }

    public String getPostgresPassword() {
        return properties.getProperty("postgres.password", "lecturepassword");
    }

    public String getMongoUri() {
        return properties.getProperty("mongodb.uri", "mongodb://localhost:27017/?serverSelectionTimeoutMS=5000");
    }

    public String getMongoDatabase() {
        return properties.getProperty("mongodb.database", "lms");
    }
}
