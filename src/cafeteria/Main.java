package cafeteria;

import cafeteria.controlador.ControladorDescuentos;
import cafeteria.descuento.CalculadoraDescuentos;
import cafeteria.modelo.MenuCafeteria;
import cafeteria.persistencia.ConexionSQLite;
import cafeteria.persistencia.ConfiguracionBD;
import cafeteria.persistencia.RepositorioDescuentos;
import cafeteria.persistencia.RepositorioDescuentosJdbc;
import cafeteria.vista.VentanaDescuentos;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

/**
 * Punto de entrada de la aplicación.
 * <p>
 * Aquí se crean los objetos y se conectan entre sí (raíz de composición):
 * vista, calculadora, repositorio JDBC y controlador.
 * </p>
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        // Swing debe construirse en el hilo de eventos (EDT).
        SwingUtilities.invokeLater(() -> {
            aplicarAspectoVisual();

            VentanaDescuentos vista = new VentanaDescuentos();
            CalculadoraDescuentos calculadora = new CalculadoraDescuentos();
            RepositorioDescuentos repositorio =
                    new RepositorioDescuentosJdbc(new ConexionSQLite(ConfiguracionBD.url()));

            ControladorDescuentos controlador = new ControladorDescuentos(
                    vista, calculadora, repositorio, MenuCafeteria.productosDisponibles());
            controlador.iniciar();
        });
    }

    /** Usa el aspecto Nimbus (incluido en el JDK); si no existe, deja el predeterminado. */
    private static void aplicarAspectoVisual() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
        } catch (ClassNotFoundException | InstantiationException
                 | IllegalAccessException | UnsupportedLookAndFeelException e) {
            System.err.println("No se pudo aplicar el aspecto Nimbus: " + e.getMessage());
        }
    }
}
