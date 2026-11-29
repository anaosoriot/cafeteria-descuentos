package cafeteria.descuento;

import cafeteria.util.FormatoMoneda;

import java.time.LocalDateTime;

/**
 * Servicio de negocio que aplica una regla de descuento a un monto.
 * <p>
 * Depende solo de la abstracción {@link ReglaDescuento} (principio de
 * inversión de dependencias): no sabe qué lambda concreta recibe ni
 * conoce la interfaz gráfica ni la base de datos.
 * </p>
 */
public class CalculadoraDescuentos {

    /**
     * Aplica la regla elegida al monto.
     *
     * @param monto  total bruto ingresado por el usuario
     * @param opcion regla de descuento seleccionada
     * @return resultado con monto original, descuento y monto final
     * @throws IllegalArgumentException si el monto es negativo o no es un número,
     *                                  o si no se eligió una regla
     */
    public ResultadoDescuento calcular(double monto, OpcionDescuento opcion) {
        if (Double.isNaN(monto) || Double.isInfinite(monto) || monto < 0) {
            throw new IllegalArgumentException(
                    "El monto debe ser un número mayor o igual a 0.");
        }
        if (opcion == null) {
            throw new IllegalArgumentException("Debe seleccionar una regla de descuento.");
        }

        ReglaDescuento regla = opcion.getRegla();

        // Aquí se ejecuta la expresión lambda de la regla elegida.
        double descuento = FormatoMoneda.redondear(regla.calcularDescuento(monto));
        // El descuento nunca es negativo ni mayor que el total.
        descuento = Math.min(Math.max(descuento, 0.0), monto);
        double montoFinal = FormatoMoneda.redondear(monto - descuento);

        return new ResultadoDescuento(FormatoMoneda.redondear(monto), descuento, montoFinal,
                opcion.getNombre(), LocalDateTime.now());
    }
}
