package cafeteria.pruebas;

import cafeteria.descuento.CalculadoraDescuentos;
import cafeteria.descuento.CatalogoDescuentos;
import cafeteria.descuento.OpcionDescuento;
import cafeteria.descuento.ReglaDescuento;
import cafeteria.descuento.ResultadoDescuento;
import cafeteria.modelo.Bebida;
import cafeteria.modelo.Comida;
import cafeteria.modelo.Pedido;
import cafeteria.modelo.Producto;
import cafeteria.modelo.Tamano;
import cafeteria.util.ConversorMonto;

import java.util.Arrays;
import java.util.List;

/**
 * Pruebas de la lógica de negocio sin frameworks externos (no usa JUnit).
 * Se ejecuta con: java -cp bin cafeteria.pruebas.PruebasLogica
 */
public final class PruebasLogica {

    private static int aprobadas = 0;
    private static int fallidas = 0;

    private PruebasLogica() {
    }

    public static void main(String[] args) {
        System.out.println("=== Pruebas de la lógica de descuentos (Unidad 2) ===");

        ReglaDescuento principal = CatalogoDescuentos.DESCUENTO_15_SI_SUPERA_10;
        OpcionDescuento opcion = new OpcionDescuento("15 % > $10", principal);
        CalculadoraDescuentos calc = new CalculadoraDescuentos();

        // Regla principal escrita con lambda: 15 % si total > 10
        ResultadoDescuento r20 = calc.calcular(20.00, opcion);
        verificar("Total $20.00 -> descuento $3.00", r20.getDescuento(), 3.00);
        verificar("Total $20.00 -> final $17.00", r20.getMontoFinal(), 17.00);
        verificar("Total $10.00 (límite) -> sin descuento",
                calc.calcular(10.00, opcion).getDescuento(), 0.00);
        verificar("Total $10.01 -> final $8.51",
                calc.calcular(10.01, opcion).getMontoFinal(), 8.51);
        verificar("Total $5.00 -> final $5.00",
                calc.calcular(5.00, opcion).getMontoFinal(), 5.00);
        verificar("Total $0.00 -> final $0.00",
                calc.calcular(0.00, opcion).getMontoFinal(), 0.00);
        verificar("aplicar() de la lambda con $100 -> $85", principal.aplicar(100.0), 85.0);

        // Lambdas adicionales (abierto/cerrado)
        ReglaDescuento happyHour = CatalogoDescuentos.HAPPY_HOUR;
        ReglaDescuento frecuente = CatalogoDescuentos.CLIENTE_FRECUENTE;
        verificar("Happy hour $30 -> descuento $6", happyHour.calcularDescuento(30.0), 6.0);
        verificar("Cliente frecuente $9 -> descuento $2",
                frecuente.calcularDescuento(9.0), 2.0);
        ReglaDescuento mejor = principal.mejorCon(happyHour).mejorCon(frecuente);
        verificar("Mejor oferta $12 -> $2.00 (fijo > 15 %)",
                mejor.calcularDescuento(12.0), 2.0);
        verificar("Mejor oferta $40 -> $8.00 (20 %)", mejor.calcularDescuento(40.0), 8.0);
        ReglaDescuento nueva = t -> t * 0.10;
        verificar("Regla nueva creada al vuelo (10 % siempre)", nueva.aplicar(50.0), 45.0);

        // Validaciones
        verificarExcepcion("Monto negativo lanza IllegalArgumentException",
                () -> calc.calcular(-1.0, opcion), IllegalArgumentException.class);
        verificarExcepcion("Texto 'abc' lanza NumberFormatException",
                () -> ConversorMonto.convertir("abc"), NumberFormatException.class);
        verificar("Conversor acepta '12,50'", ConversorMonto.convertir("12,50"), 12.50);
        verificar("Conversor acepta '$ 20'", ConversorMonto.convertir("$ 20"), 20.00);

        // Herencia y polimorfismo
        Producto capuchino = new Bebida("B02", "Capuchino", 2.50, Tamano.GRANDE, true);
        Producto sandwich = new Comida("C02", "Sándwich", 6.50, false, true);
        verificar("Bebida grande: 2.50 x 1.4 = 3.50", capuchino.calcularPrecio(), 3.50);
        verificar("Comida para llevar: 6.50 + 0.50 = 7.00", sandwich.calcularPrecio(), 7.00);
        List<Producto> productos = Arrays.asList(capuchino, sandwich);
        double suma = productos.stream().mapToDouble(Producto::calcularPrecio).sum();
        verificar("Lista polimórfica suma 10.50", suma, 10.50);

        Pedido pedido = new Pedido();
        pedido.agregar(capuchino, 2);
        pedido.agregar(sandwich, 1);
        double total = pedido.calcularTotal();
        verificar("Pedido 2 capuchinos + 1 sándwich = 14.00", total, 14.00);
        verificar("Pedido de $14.00 con regla principal -> $11.90",
                calc.calcular(total, opcion).getMontoFinal(), 11.90);

        System.out.println("-----------------------------------------------------");
        System.out.printf("Resultado: %d aprobadas, %d fallidas%n", aprobadas, fallidas);
        if (fallidas > 0) {
            System.exit(1);
        }
    }

    private static void verificar(String descripcion, double obtenido, double esperado) {
        boolean ok = Math.abs(obtenido - esperado) < 0.001;
        String detalle = String.format("esperado %.2f, obtenido %.2f", esperado, obtenido);
        registrar(ok, descripcion, detalle);
    }

    private static void verificarExcepcion(String descripcion, Runnable accion,
                                           Class<? extends Exception> tipo) {
        try {
            accion.run();
            registrar(false, descripcion, "no se lanzó " + tipo.getSimpleName());
        } catch (RuntimeException e) {
            registrar(tipo.isInstance(e), descripcion,
                    "se lanzó " + e.getClass().getSimpleName());
        }
    }

    private static void registrar(boolean ok, String descripcion, String detalle) {
        if (ok) {
            aprobadas++;
            System.out.println("[OK]    " + descripcion);
        } else {
            fallidas++;
            System.out.println("[FALLA] " + descripcion + " -> " + detalle);
        }
    }
}
