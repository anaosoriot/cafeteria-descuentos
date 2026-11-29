package cafeteria.controlador;

import cafeteria.descuento.CalculadoraDescuentos;
import cafeteria.descuento.CatalogoDescuentos;
import cafeteria.descuento.OpcionDescuento;
import cafeteria.descuento.ResultadoDescuento;
import cafeteria.modelo.Pedido;
import cafeteria.modelo.Producto;
import cafeteria.persistencia.ConfiguracionBD;
import cafeteria.persistencia.RepositorioDescuentos;
import cafeteria.util.ConversorMonto;
import cafeteria.util.FormatoMoneda;
import cafeteria.vista.VentanaDescuentos;

import java.sql.SQLException;
import java.util.List;

/**
 * Controlador (patrón MVC). Conecta la vista Swing con la lógica de
 * descuentos y con el repositorio JDBC.
 * <p>
 * Recibe sus dependencias por el constructor (inversión de dependencias),
 * así la vista no conoce la base de datos y el modelo no conoce Swing.
 * </p>
 */
public class ControladorDescuentos {

    private static final String SANGRIA = "        ";
    private static final String AVISO_SIN_HISTORIAL =
            "La calculadora funciona igual, pero los cálculos no se guardarán.";

    private final VentanaDescuentos vista;
    private final CalculadoraDescuentos calculadora;
    private final RepositorioDescuentos repositorio;
    private final List<Producto> menu;
    private final Pedido pedido = new Pedido();

    private boolean baseDatosDisponible;

    public ControladorDescuentos(VentanaDescuentos vista, CalculadoraDescuentos calculadora,
                                 RepositorioDescuentos repositorio, List<Producto> menu) {
        this.vista = vista;
        this.calculadora = calculadora;
        this.repositorio = repositorio;
        this.menu = menu;
    }

    /** Prepara la vista, registra los eventos e intenta la conexión JDBC al iniciar. */
    public void iniciar() {
        vista.cargarProductos(menu);
        vista.cargarOpcionesDescuento(CatalogoDescuentos.opcionesDisponibles());

        // ActionListener del botón "Calcular Descuento", escrito como expresión lambda.
        vista.alCalcular(evento -> calcularDescuento());
        vista.alAgregarProducto(evento -> agregarProductoAlPedido());
        vista.alLimpiar(evento -> limpiar());
        vista.alVerHistorial(evento -> mostrarHistorial());

        vista.setVisible(true);
        conectarBaseDeDatos();
        vista.enfocarMonto();
    }

    // ---------------------------------------- conexión inicial

    /**
     * Intenta la conexión JDBC al iniciar la aplicación. Los errores se
     * capturan de forma específica y se muestran en el JTextArea; la
     * aplicación sigue funcionando aunque la base de datos no esté disponible.
     */
    private void conectarBaseDeDatos() {
        vista.mostrarMensaje("Intentando conexión JDBC a " + ConfiguracionBD.url() + " ...");
        try {
            String info = repositorio.verificarConexion();
            repositorio.crearTablaSiNoExiste();
            int registros = repositorio.contarRegistros();

            baseDatosDisponible = true;
            vista.mostrarMensaje("[OK] Conexión exitosa: " + info);
            vista.mostrarMensaje("[OK] Tabla 'descuentos_aplicados' lista ("
                    + registros + " registros guardados).");
            vista.setEstadoBD(true, "conectada (SQLite) - historial activo");

        } catch (ClassNotFoundException e) {
            baseDatosDisponible = false;
            vista.mostrarError("No se encontró el driver JDBC de SQLite (clase "
                    + e.getMessage() + ").");
            vista.mostrarMensaje(SANGRIA + "Solución: copie sqlite-jdbc-x.y.z.jar"
                    + " en la carpeta lib/ y ejecute con");
            vista.mostrarMensaje(SANGRIA + "el classpath \"bin;lib/*\" (Windows)"
                    + " o \"bin:lib/*\" (Linux/Mac).");
            vista.mostrarMensaje(SANGRIA + AVISO_SIN_HISTORIAL);
            vista.setEstadoBD(false, "sin driver JDBC (ClassNotFoundException)");

        } catch (SQLException e) {
            baseDatosDisponible = false;
            vista.mostrarError("No fue posible conectar con la base de datos: "
                    + e.getMessage());
            String estadoSql = e.getSQLState() == null ? "no informado" : e.getSQLState();
            vista.mostrarMensaje(SANGRIA + "SQLState: " + estadoSql
                    + " | código de error: " + e.getErrorCode());
            vista.mostrarMensaje(SANGRIA + "Verifique la ruta del archivo .db"
                    + " y los permisos de la carpeta.");
            vista.mostrarMensaje(SANGRIA + AVISO_SIN_HISTORIAL);
            vista.setEstadoBD(false, "error de conexión (SQLException)");

        } catch (LinkageError e) {
            // Driver presente pero incompleto (versiones 3.43 a 3.46 sin slf4j-api).
            baseDatosDisponible = false;
            vista.mostrarError("El driver JDBC está incompleto: falta la clase "
                    + e.getMessage());
            vista.mostrarMensaje(SANGRIA + "Use una versión reciente de sqlite-jdbc"
                    + " o agregue slf4j-api-1.7.36.jar en lib/.");
            vista.mostrarMensaje(SANGRIA + AVISO_SIN_HISTORIAL);
            vista.setEstadoBD(false, "driver JDBC incompleto");
        }
        vista.mostrarMensaje("");
    }

    // ---------------------------------------- eventos

    /**
     * Lógica del ActionListener del botón "Calcular Descuento":
     * 1) obtiene el monto del JTextField, 2) aplica la regla lambda y
     * 3) muestra el monto final en la GUI. Además guarda el cálculo en la BD.
     */
    private void calcularDescuento() {
        // 1. Obtener el monto del JTextField
        double monto;
        try {
            monto = ConversorMonto.convertir(vista.getMontoIngresado());
        } catch (NumberFormatException e) {
            vista.mostrarError(e.getMessage());
            vista.enfocarMonto();
            return;
        }

        // 2. Aplicar la lógica lambda (la regla seleccionada es una expresión lambda)
        OpcionDescuento opcion = vista.getOpcionSeleccionada();
        ResultadoDescuento resultado;
        try {
            resultado = calculadora.calcular(monto, opcion);
        } catch (IllegalArgumentException e) {
            vista.mostrarError(e.getMessage());
            return;
        }

        // 3. Mostrar el monto final en la GUI
        vista.mostrarResultado(resultado);

        // 4. Guardar el cálculo en la base de datos (si hay conexión)
        guardarEnBaseDeDatos(resultado);
    }

    private void guardarEnBaseDeDatos(ResultadoDescuento resultado) {
        if (!baseDatosDisponible) {
            vista.mostrarMensaje("(Cálculo no guardado: la base de datos"
                    + " no está disponible.)");
            vista.mostrarMensaje("");
            return;
        }
        try {
            long id = repositorio.guardar(resultado);
            vista.mostrarMensaje("[BD] Cálculo guardado con id #" + id + ".");
        } catch (ClassNotFoundException e) {
            vista.mostrarError("Driver JDBC no disponible al guardar: " + e.getMessage());
        } catch (SQLException e) {
            vista.mostrarError("No se pudo guardar el cálculo: " + e.getMessage()
                    + " (SQLState " + e.getSQLState() + ")");
        }
        vista.mostrarMensaje("");
    }

    private void agregarProductoAlPedido() {
        Producto producto = vista.getProductoSeleccionado();
        int cantidad = vista.getCantidad();
        if (producto == null) {
            vista.mostrarError("Seleccione un producto del menú.");
            return;
        }
        pedido.agregar(producto, cantidad);
        double total = pedido.calcularTotal();
        vista.setMonto(total);
        vista.mostrarMensaje(String.format("+ %d x %s = %s   | Total del pedido: %s",
                cantidad, producto.getDescripcion(),
                FormatoMoneda.formatear(producto.calcularPrecio() * cantidad),
                FormatoMoneda.formatear(total)));
    }

    private void mostrarHistorial() {
        if (!baseDatosDisponible) {
            vista.mostrarError("El historial no está disponible porque no hay conexión"
                    + " con la base de datos.");
            return;
        }
        try {
            List<String> filas = repositorio.listarUltimos(5);
            vista.mostrarMensaje("------------- ÚLTIMOS CÁLCULOS GUARDADOS EN LA BD"
                    + " -------------");
            if (filas.isEmpty()) {
                vista.mostrarMensaje("(Todavía no hay cálculos guardados.)");
            } else {
                filas.forEach(vista::mostrarMensaje);
            }
            vista.mostrarMensaje("Total de registros: " + repositorio.contarRegistros());
            vista.mostrarMensaje("");
        } catch (ClassNotFoundException e) {
            vista.mostrarError("Driver JDBC no disponible: " + e.getMessage());
        } catch (SQLException e) {
            vista.mostrarError("No se pudo leer el historial: " + e.getMessage());
        }
    }

    private void limpiar() {
        pedido.limpiar();
        vista.limpiar();
        vista.mostrarMensaje("Formulario y pedido reiniciados. Base de datos: "
                + (baseDatosDisponible ? "conectada." : "no disponible."));
        vista.mostrarMensaje("");
    }
}
