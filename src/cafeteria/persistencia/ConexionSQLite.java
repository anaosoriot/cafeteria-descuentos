package cafeteria.persistencia;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Fábrica de conexiones JDBC a SQLite.
 * <p>
 * Solo abre la conexión; quien la usa debe cerrarla, y en este proyecto
 * siempre se hace con try-with-resources.
 * </p>
 */
public class ConexionSQLite {

    private final String url;

    public ConexionSQLite(String url) {
        this.url = url;
    }

    /**
     * Carga el driver y abre una conexión nueva.
     *
     * @return conexión abierta (debe cerrarse con try-with-resources)
     * @throws ClassNotFoundException si el .jar del driver no está en el classpath
     * @throws SQLException           si la base de datos no se puede abrir
     */
    public Connection abrir() throws ClassNotFoundException, SQLException {
        // Lanza ClassNotFoundException si el .jar del driver no está en el classpath.
        Class.forName(ConfiguracionBD.DRIVER);
        // Lanza SQLException si la base de datos no se puede abrir.
        return DriverManager.getConnection(url);
    }

    public String getUrl() {
        return url;
    }
}
