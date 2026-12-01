package cafeteria.persistencia;

import cafeteria.descuento.ResultadoDescuento;

import java.sql.SQLException;
import java.util.List;

/**
 * Contrato de persistencia del historial de descuentos.
 * <p>
 * El controlador depende de esta interfaz y no de JDBC directamente
 * (principio de inversión de dependencias). Se podría cambiar SQLite por
 * otro motor creando otra implementación.
 * </p>
 */
public interface RepositorioDescuentos {

    /**
     * Abre una conexión de prueba y ejecuta una consulta simple.
     *
     * @return descripción del motor y del driver
     */
    String verificarConexion() throws ClassNotFoundException, SQLException;

    /** Crea la tabla del historial si todavía no existe. */
    void crearTablaSiNoExiste() throws ClassNotFoundException, SQLException;

    /**
     * Guarda un cálculo de descuento.
     *
     * @return id generado para el registro
     */
    long guardar(ResultadoDescuento resultado) throws ClassNotFoundException, SQLException;

    /** @return cantidad de registros guardados */
    int contarRegistros() throws ClassNotFoundException, SQLException;

    /**
     * @param limite cantidad máxima de registros
     * @return últimos registros en formato de texto, del más reciente al más antiguo
     */
    List<String> listarUltimos(int limite) throws ClassNotFoundException, SQLException;
}
