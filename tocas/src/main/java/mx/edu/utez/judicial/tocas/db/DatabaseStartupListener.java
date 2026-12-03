package mx.edu.utez.judicial.tocas.db;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import mx.edu.utez.judicial.common.db.Database;
import mx.edu.utez.judicial.common.db.SqlMigrator;

/** Applies the Tocas migrations and seeds test users when the app starts. Never crashes the deployment. */
@WebListener
public class DatabaseStartupListener implements ServletContextListener {

    static final List<String> MIGRATIONS = List.of("V001__create_tocas_tables.sql");

    private static final Logger LOG = Logger.getLogger(DatabaseStartupListener.class.getName());

    @Override
    public void contextInitialized(ServletContextEvent event) {
        TocasDaos.configured().ifPresentOrElse(this::prepare,
            () -> LOG.warning("Base de datos de Tocas no configurada: migraciones y usuarios de prueba omitidos."));
    }

    private void prepare(Database database) {
        try {
            new SqlMigrator(database, getClass().getClassLoader()).migrate("db/migration", MIGRATIONS);
            TocasSeed.seedIfEmpty(database);
            TocasDaos.markReadyAfterMigration();
            LOG.info("Base de datos de Tocas lista: migraciones aplicadas.");
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "No se pudo preparar la base de datos de Tocas (el módulo sigue sin BD): "
                + rootCause(e).getMessage(), e);
        }
    }

    private static Throwable rootCause(Throwable error) {
        Throwable cause = error;
        while (cause.getCause() != null) {
            cause = cause.getCause();
        }
        return cause;
    }
}
