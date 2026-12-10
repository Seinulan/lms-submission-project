package cc.ku.ict.lms.repository;

public enum DatabaseType {
    POSTGRESQL,
    MONGODB;

    public static DatabaseType fromText(String text) {
        String value = text.trim().toLowerCase();
        if (value.equals("1") || value.startsWith("postgres")) {
            return POSTGRESQL;
        }
        if (value.equals("2") || value.startsWith("mongo")) {
            return MONGODB;
        }
        throw new IllegalArgumentException("Unknown database: " + text);
    }
}
