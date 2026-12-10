package cc.ku.ict.lms.repository;

import cc.ku.ict.lms.config.DatabaseConfig;

public final class RepositoryFactory {

    private RepositoryFactory() {
    }

    public static ISubmissionRepository create(DatabaseType type, DatabaseConfig config) {
        return switch (type) {
            case POSTGRESQL -> new SubmissionPostgresqlImplementation(
                    config.getPostgresUrl(), config.getPostgresUser(), config.getPostgresPassword());
            case MONGODB -> new SubmissionMongodbImplementation(
                    config.getMongoUri(), config.getMongoDatabase());
        };
    }
}
