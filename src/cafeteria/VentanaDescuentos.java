package cafeteria.vista;

import cafeteria.descuento.OpcionDescuento;
import cafeteria.descuento.ResultadoDescuento;
import cafeteria.modelo.Producto;
import cafeteria.util.FormatoMoneda;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.Locale;

/**
 * Ventana principal (vista) de la aplicación.
 * <p>
 * Solo construye y muestra componentes Swing. No calcula descuentos ni
 * accede a la base de datos: esas tareas son del controlador y del modelo
 * (bajo acoplamiento entre capas).
 * </p>
 */
public final class VentanaDescuentos extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final Color VERDE = new Color(0, 110, 60);
    private static final Color ROJO = new Color(170, 30, 30);

    private final JComboBox<Producto> cmbProductos = new JComboBox<>();
    private final JSpinner spnCantidad = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));
    private final JButton btnAgregar = new JButton("Agregar al pedido");

    private final JTextField txtMonto = new JTextField(12);
    private final JComboBox<OpcionDescuento> cmbReglas = new JComboBox<>();

    private final JButton btnCalcular = new JButton("Calcular Descuento");
    private final JButton btnLimpiar = new JButton("Limpiar");
    private final JButton btnHistorial = new JButton("Ver historial (BD)");

    private final JLabel lblTotalFinal = new JLabel("Total a pagar: --");
    private final JTextArea txtResultado = new JTextArea(17, 84);
    private final JLabel lblEstadoBD = new JLabel("Base de datos: verificando...");

    public VentanaDescuentos() {
        super("Cafetería - Gestión de descuentos");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setContentPane(crearPanelPrincipal());
        getRootPane().setDefaultButton(btnCalcular);   // Enter = Calcular Descuento
        pack();
        setMinimumSize(new Dimension(880, 700));
        setLocationRelativeTo(null);
    }

    // ---------------------------------------- construcción

    private JPanel crearPanelPrincipal() {
        JPanel principal = new JPanel(new BorderLayout(10, 10));
        principal.setBorder(BorderFactory.createEmptyBorder(12, 14, 8, 14));
        principal.add(crearEncabezado(), BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(10, 10));
        centro.add(crearFormulario(), BorderLayout.NORTH);
        centro.add(crearAreaResultados(), BorderLayout.CENTER);
        principal.add(centro, BorderLayout.CENTER);

        principal.add(crearBarraEstado(), BorderLayout.SOUTH);
        return principal;
    }

    private JPanel crearEncabezado() {
        JPanel encabezado = new JPanel(new BorderLayout());
        JLabel titulo = new JLabel("Cafetería · Gestión de descuentos");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 20f));
        JLabel subtitulo = new JLabel("Escriba el monto total del pedido"
                + " (o ármelo desde el menú) y pulse \"Calcular Descuento\".");
        encabezado.add(titulo, BorderLayout.NORTH);
        encabezado.add(subtitulo, BorderLayout.SOUTH);
        return encabezado;
    }

    private JPanel crearFormulario() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Datos del pedido"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 6, 5, 6);
        c.anchor = GridBagConstraints.WEST;

        // Fila 0: producto del menú + cantidad + agregar
        c.gridx = 0; c.gridy = 0; c.weightx = 0; c.fill = GridBagConstraints.NONE;
        form.add(new JLabel("Producto del menú:"), c);
        c.gridx = 1; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL;
        form.add(cmbProductos, c);
        c.gridx = 2; c.weightx = 0; c.fill = GridBagConstraints.NONE;
        form.add(new JLabel("Cant.:"), c);
        c.gridx = 3;
        form.add(spnCantidad, c);
        c.gridx = 4;
        form.add(btnAgregar, c);

        // Fila 1: monto total (JTextField)
        c.gridx = 0; c.gridy = 1;
        form.add(new JLabel("Monto total ($):"), c);
        c.gridx = 1; c.fill = GridBagConstraints.HORIZONTAL;
        txtMonto.setFont(txtMonto.getFont().deriveFont(Font.BOLD, 15f));
        txtMonto.setToolTipText("Ejemplo: 25.50");
        form.add(txtMonto, c);

        // Fila 2: regla de descuento
        c.gridx = 0; c.gridy = 2; c.fill = GridBagConstraints.NONE;
        form.add(new JLabel("Regla de descuento:"), c);
        c.gridx = 1; c.gridwidth = 4; c.fill = GridBagConstraints.HORIZONTAL;
        form.add(cmbReglas, c);

        // Fila 3: botones + total final
        JPanel acciones = new JPanel(new BorderLayout());
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        btnCalcular.setFont(btnCalcular.getFont().deriveFont(Font.BOLD));
        botones.add(btnCalcular);
        botones.add(btnLimpiar);
        botones.add(btnHistorial);
        acciones.add(botones, BorderLayout.WEST);
        lblTotalFinal.setFont(lblTotalFinal.getFont().deriveFont(Font.BOLD, 18f));
        lblTotalFinal.setForeground(VERDE);
        acciones.add(lblTotalFinal, BorderLayout.EAST);

        c.gridx = 0; c.gridy = 3; c.gridwidth = 5; c.fill = GridBagConstraints.HORIZONTAL;
        form.add(acciones, c);
        return form;
    }

    private JScrollPane crearAreaResultados() {
        txtResultado.setEditable(false);
        txtResultado.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        txtResultado.setLineWrap(false);
        JScrollPane scroll = new JScrollPane(txtResultado);
        scroll.setBorder(BorderFactory.createTitledBorder(
                "Resultado y mensajes de conexión"));
        return scroll;
    }

    private JPanel crearBarraEstado() {
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        lblEstadoBD.setFont(lblEstadoBD.getFont().deriveFont(Font.BOLD));
        barra.add(lblEstadoBD);
        return barra;
    }

    // ---------------------------------------- carga de datos

    public void cargarProductos(List<Producto> productos) {
        cmbProductos.removeAllItems();
        productos.forEach(cmbProductos::addItem);
    }

    public void cargarOpcionesDescuento(List<OpcionDescuento> opciones) {
        cmbReglas.removeAllItems();
        opciones.forEach(cmbReglas::addItem);
    }

    // ---------------------------------------- registro de eventos

    public void alCalcular(ActionListener listener) {
        btnCalcular.addActionListener(listener);
    }

    public void alAgregarProducto(ActionListener listener) {
        btnAgregar.addActionListener(listener);
    }

    public void alLimpiar(ActionListener listener) {
        btnLimpiar.addActionListener(listener);
    }

    public void alVerHistorial(ActionListener listener) {
        btnHistorial.addActionListener(listener);
    }

    // ---------------------------------------- lectura de la entrada

    public String getMontoIngresado() {
        return txtMonto.getText();
    }

    public void setMonto(double monto) {
        txtMonto.setText(String.format(Locale.US, "%.2f", monto));
    }

    public Producto getProductoSeleccionado() {
        return (Producto) cmbProductos.getSelectedItem();
    }

    public int getCantidad() {
        return (Integer) spnCantidad.getValue();
    }

    public OpcionDescuento getOpcionSeleccionada() {
        return (OpcionDescuento) cmbReglas.getSelectedItem();
    }

    public void enfocarMonto() {
        txtMonto.requestFocusInWindow();
        txtMonto.selectAll();
    }

    // ---------------------------------------- salida

    public void mostrarMensaje(String mensaje) {
        txtResultado.append(mensaje + System.lineSeparator());
        txtResultado.setCaretPosition(txtResultado.getDocument().getLength());
    }

    public void mostrarError(String mensaje) {
        mostrarMensaje("[ERROR] " + mensaje);
    }

    public void mostrarResultado(ResultadoDescuento r) {
        String n = System.lineSeparator();
        String etiquetaDescuento = String.format(Locale.US, "Descuento (%.1f %%)",
                r.getPorcentajeAplicado());
        String signo = r.tieneDescuento() ? "-" : "";
        String texto = "------------------ RESULTADO DEL CÁLCULO ------------------" + n
                + String.format("%-20s: %s%n", "Regla aplicada", r.getNombreRegla())
                + String.format("%-20s: %12s%n", "Monto ingresado",
                        FormatoMoneda.formatear(r.getMontoOriginal()))
                + String.format("%-20s: %12s%n", etiquetaDescuento,
                        signo + FormatoMoneda.formatear(r.getDescuento()))
                + String.format("%-20s: %12s%n", "MONTO FINAL",
                        FormatoMoneda.formatear(r.getMontoFinal()))
                + (r.tieneDescuento() ? ""
                        : "(El monto no cumple la condición de la regla: 0 % de descuento)"
                                + n)
                + "-----------------------------------------------------------";
        mostrarMensaje(texto);
        lblTotalFinal.setText("Total a pagar: " + FormatoMoneda.formatear(r.getMontoFinal()));
    }

    public void limpiar() {
        txtMonto.setText("");
        txtResultado.setText("");
        lblTotalFinal.setText("Total a pagar: --");
        spnCantidad.setValue(1);
        if (cmbReglas.getItemCount() > 0) {
            cmbReglas.setSelectedIndex(0);
        }
        enfocarMonto();
    }

    public void setEstadoBD(boolean conectada, String texto) {
        lblEstadoBD.setText("Base de datos: " + texto);
        lblEstadoBD.setForeground(conectada ? VERDE : ROJO);
    }
}
