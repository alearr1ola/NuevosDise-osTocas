package mx.edu.utez.judicial.peritos.dao;

import java.util.Optional;
import mx.edu.utez.judicial.common.db.Database;
import mx.edu.utez.judicial.common.db.DatabaseConfig;

public final class PeritosDaos {

    private static final Optional<Database> DATABASE =
        DatabaseConfig.fromEnvironment("PERITOS").map(Database::new);

    private static final ExpertDao EXPERTS = DATABASE
        .<ExpertDao>map(JdbcExpertDao::new)
        .orElseGet(InMemoryExpertDao::getInstance);

    private PeritosDaos() {
    }

    public static Optional<Database> database() {
        return DATABASE;
    }

    public static ExpertDao experts() {
        return EXPERTS;
    }
}
