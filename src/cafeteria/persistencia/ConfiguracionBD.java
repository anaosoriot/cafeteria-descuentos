package cafeteria.persistencia;

/**
 * Parámetros de conexión a la base de datos local SQLite.
 * <p>
 * La URL se puede cambiar sin recompilar con la propiedad del sistema
 * {@code -Dcafeteria.db.url=...} (útil para probar el manejo de errores).
 * </p>
 */
public final class ConfiguracionBD {

    /** Clase del driver JDBC de SQLite (archivo sqlite-jdbc-x.y.z.jar en lib/). */
    public static final String DRIVER = "org.sqlite.JDBC";

    /** Base de datos local: archivo cafeteria.db en la carpeta del proyecto. */
    public static final String URL_POR_DEFECTO = "jdbc:sqlite:cafeteria.db";

    private ConfiguracionBD() {
        // Clase de utilidad: no se instancia.
    }

    public static String url() {
        return System.getProperty("cafeteria.db.url", URL_POR_DEFECTO);
    }
}
