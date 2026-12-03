package mx.edu.utez.judicial.tocas.db;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.logging.Logger;
import mx.edu.utez.judicial.common.db.Database;
import mx.edu.utez.judicial.tocas.dao.jdbc.JdbcUserDao;
import mx.edu.utez.judicial.tocas.domain.Domain;
import mx.edu.utez.judicial.tocas.service.PasswordHasher;

/** Test users (one per role) plus a few salas and tocas, only when the users table is empty. */
public final class TocasSeed {
    private static final Logger LOG = Logger.getLogger(TocasSeed.class.getName());

    public static final String ADMIN_EMAIL = "admin@tocas.test";
    public static final String ADMIN_PASSWORD = "Admin2026!";
    public static final String ADMIN_TOCAS_EMAIL = "admintocas@tocas.test";
    public static final String ADMIN_TOCAS_PASSWORD = "AdminTocas2026!";
    public static final String MAGISTRADO_EMAIL = "magistrado@tocas.test";
    public static final String MAGISTRADO_PASSWORD = "Magistrado2026!";

    private TocasSeed() {}

    public static void seedIfEmpty(Database db) {
        if (new JdbcUserDao(db).count() > 0) {
            LOG.info("La tabla users ya tiene datos: no se insertan usuarios de prueba.");
            return;
        }
        Tx.write(db, c -> {
            user(c, ADMIN_EMAIL, "Administrador del Sistema", Domain.ADMINISTRADOR, ADMIN_PASSWORD);
            user(c, ADMIN_TOCAS_EMAIL, "Administrador de Tocas", Domain.ADMIN_TOCAS, ADMIN_TOCAS_PASSWORD);
            int mag = user(c, MAGISTRADO_EMAIL, "Ricardo Salgado", Domain.MAGISTRADO, MAGISTRADO_PASSWORD);
            int salaCiv = sala(c, "Segunda Sala Civil", "Edificio B, piso 2", "CIV", mag, "OCUPADA", null);
            int salaFam = sala(c, "Primera Sala Familiar", "Edificio A, piso 1", "FAM", null, "DISPONIBLE", LocalDate.of(2026, 12, 15));
            toca(c, 418, "2025/00412/12", "CIV", "Juzgado de Zapata", "Paloma", "Alejandro", salaCiv, mag, "NUEVA", LocalDate.of(2026, 10, 2));
            toca(c, 391, "2025/00287/03", "CIV", "Juzgado 2.º Civil", "Canelo Álvarez", "Gilberto Mora", salaCiv, mag, "PROXIMA", LocalDate.of(2026, 9, 28));
            toca(c, 402, "2025/00533/07", "FAM", "Juzgado de Cuautla", "Lian Joel", "Ángel Rafael", salaFam, null, "NUEVA", LocalDate.of(2026, 10, 5));
            LOG.info("Usuarios de prueba, salas y tocas semilla insertados.");
            return null;
        });
    }

    private static int user(Connection c, String email, String name, String role, String password) throws SQLException {
        String salt = PasswordHasher.newSalt();
        return JdbcUserDao.insert(c, email, name, role, PasswordHasher.hash(password, salt), salt);
    }

    private static int sala(Connection c, String nombre, String ubicacion, String materia, Integer titular, String estado,
                            LocalDate libre) throws SQLException {
        return Tx.insert(c, "INSERT INTO salas (nombre, ubicacion, materia, magistrado_titular_id, estado, fecha_libre) VALUES (?, ?, ?, ?, ?, ?)", ps -> {
            ps.setString(1, nombre);
            ps.setString(2, ubicacion);
            ps.setString(3, materia);
            Rs.setInt(ps, 4, titular);
            ps.setString(5, estado);
            Rs.setDate(ps, 6, libre);
        });
    }

    private static void toca(Connection c, int num, String expediente, String materia, String juzgado, String actor,
                             String demandado, int salaId, Integer magId, String estado, LocalDate fecha) throws SQLException {
        int id = Tx.insert(c, "INSERT INTO tocas (folio, folio_num, folio_anio, expediente_origen, materia, juzgado_origen, actor, "
            + "demandado, sala_id, magistrado_id, estado, fecha_recepcion) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)", ps -> {
                ps.setString(1, String.format("T-%06d/%d", num, fecha.getYear()));
                ps.setInt(2, num);
                ps.setInt(3, fecha.getYear());
                ps.setString(4, expediente);
                ps.setString(5, materia);
                ps.setString(6, juzgado);
                ps.setString(7, actor);
                ps.setString(8, demandado);
                ps.setInt(9, salaId);
                Rs.setInt(ps, 10, magId);
                ps.setString(11, estado);
                Rs.setDate(ps, 12, fecha);
            });
        doc(c, id, "PRIMERA_INSTANCIA", "Demanda inicial", 14, fecha.minusDays(60));
        doc(c, id, "PRIMERA_INSTANCIA", "Sentencia de primera instancia", 22, fecha.minusDays(10));
        doc(c, id, "SEGUNDA_INSTANCIA", "Escrito de agravios", 9, fecha);
    }

    private static void doc(Connection c, int tocaId, String instancia, String titulo, int paginas, LocalDate fecha) throws SQLException {
        Tx.insert(c, "INSERT INTO toca_documents (toca_id, instancia, titulo, paginas, url_pdf, fecha) VALUES (?, ?, ?, ?, ?, ?)", ps -> {
            ps.setInt(1, tocaId);
            ps.setString(2, instancia);
            ps.setString(3, titulo);
            ps.setInt(4, paginas);
            ps.setString(5, "/docs/demo/" + tocaId + "-" + titulo.toLowerCase().replace(' ', '-') + ".pdf");
            Rs.setDate(ps, 6, fecha);
        });
    }
}
