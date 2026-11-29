package cafeteria.persistencia;

import cafeteria.descuento.ResultadoDescuento;
import cafeteria.util.FormatoMoneda;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación JDBC del repositorio sobre SQLite.
 * <p>
 * Todas las operaciones usan <b>try-with-resources</b>: la conexión, la
 * sentencia y el ResultSet se cierran automáticamente al terminar el
 * bloque, incluso si ocurre una excepción.
 * </p>
 */
public class RepositorioDescuentosJdbc implements RepositorioDescuentos {

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final String SQL_CREAR_TABLA =
            "CREATE TABLE IF NOT EXISTS descuentos_aplicados ("
            + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
            + " fecha TEXT NOT NULL,"
            + " monto_original REAL NOT NULL,"
            + " descuento REAL NOT NULL,"
            + " monto_final REAL NOT NULL,"
            + " regla TEXT NOT NULL)";

    private static final String SQL_INSERTAR =
            "INSERT INTO descuentos_aplicados"
            + " (fecha, monto_original, descuento, monto_final, regla)"
            + " VALUES (?, ?, ?, ?, ?)";

    private static final String SQL_ULTIMO_ID = "SELECT last_insert_rowid()";

    private static final String SQL_CONTAR = "SELECT COUNT(*) FROM descuentos_aplicados";

    private static final String SQL_LISTAR =
            "SELECT id, fecha, monto_original, descuento, monto_final, regla"
            + " FROM descuentos_aplicados ORDER BY id DESC LIMIT ?";

    private final ConexionSQLite conexion;

    public RepositorioDescuentosJdbc(ConexionSQLite conexion) {
        this.conexion = conexion;
    }

    @Override
    public String verificarConexion() throws ClassNotFoundException, SQLException {
        // try-with-resources: Connection, Statement y ResultSet se cierran solos.
        try (Connection cn = conexion.abrir();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery("SELECT sqlite_version()")) {

            DatabaseMetaData meta = cn.getMetaData();
            String version = rs.next() ? rs.getString(1) : "desconocida";
            return meta.getDatabaseProductName() + " " + version
                    + " | driver " + meta.getDriverName() + " " + meta.getDriverVersion();
        }
    }

    @Override
    public void crearTablaSiNoExiste() throws ClassNotFoundException, SQLException {
        try (Connection cn = conexion.abrir();
             Statement st = cn.createStatement()) {
            st.executeUpdate(SQL_CREAR_TABLA);
        }
    }

    @Override
    public long guardar(ResultadoDescuento r) throws ClassNotFoundException, SQLException {
        try (Connection cn = conexion.abrir();
             PreparedStatement ps = cn.prepareStatement(SQL_INSERTAR)) {

            ps.setString(1, r.getFecha().format(FORMATO_FECHA));
            ps.setDouble(2, r.getMontoOriginal());
            ps.setDouble(3, r.getDescuento());
            ps.setDouble(4, r.getMontoFinal());
            ps.setString(5, r.getNombreRegla());
            ps.executeUpdate();

            try (Statement st = cn.createStatement();
                 ResultSet rs = st.executeQuery(SQL_ULTIMO_ID)) {
                return rs.next() ? rs.getLong(1) : -1L;
            }
        }
    }

    @Override
    public int contarRegistros() throws ClassNotFoundException, SQLException {
        try (Connection cn = conexion.abrir();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery(SQL_CONTAR)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    @Override
    public List<String> listarUltimos(int limite)
            throws ClassNotFoundException, SQLException {
        List<String> filas = new ArrayList<>();
        try (Connection cn = conexion.abrir();
             PreparedStatement ps = cn.prepareStatement(SQL_LISTAR)) {

            ps.setInt(1, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String regla = rs.getString("regla");
                    if (regla.length() > 27) {
                        regla = regla.substring(0, 26) + "…";
                    }
                    filas.add(String.format("#%-3d %s  %9s  -%8s  = %9s  %s",
                            rs.getLong("id"),
                            rs.getString("fecha"),
                            FormatoMoneda.formatear(rs.getDouble("monto_original")),
                            FormatoMoneda.formatear(rs.getDouble("descuento")),
                            FormatoMoneda.formatear(rs.getDouble("monto_final")),
                            regla));
                }
            }
        }
        return filas;
    }
}
