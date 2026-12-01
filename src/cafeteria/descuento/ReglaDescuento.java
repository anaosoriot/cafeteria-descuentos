package cafeteria.descuento;

/**
 * Interfaz funcional que define cómo se calcula un descuento.
 * <p>
 * Tiene un único método abstracto ({@link #calcularDescuento(double)}), por
 * lo que cualquier regla se puede escribir como una expresión lambda:
 * </p>
 * <pre>
 *     ReglaDescuento regla = total -&gt; total &gt; 10 ? total * 0.15 : 0.0;
 * </pre>
 * <p>
 * Principio abierto/cerrado (SOLID): para crear una regla nueva se escribe
 * otra lambda; no hay que modificar esta interfaz ni la calculadora.
 * </p>
 */
@FunctionalInterface
public interface ReglaDescuento {

    /**
     * Calcula el valor del descuento para un total dado.
     *
     * @param total total bruto del pedido (mayor o igual a cero)
     * @return valor que se resta al total (no el total final)
     */
    double calcularDescuento(double total);

    /**
     * Aplica la regla y devuelve el monto final a pagar. Nunca es negativo.
     *
     * @param total total bruto del pedido
     * @return total menos el descuento
     */
    default double aplicar(double total) {
        return Math.max(0.0, total - calcularDescuento(total));
    }

    /**
     * Combina esta regla con otra y se queda con el descuento mayor.
     *
     * @param otra regla con la que se compara
     * @return nueva regla (lambda) que devuelve el mejor descuento
     */
    default ReglaDescuento mejorCon(ReglaDescuento otra) {
        return total -> Math.max(this.calcularDescuento(total),
                                 otra.calcularDescuento(total));
    }

    /** Regla que nunca aplica descuento. */
    static ReglaDescuento sinDescuento() {
        return total -> 0.0;
    }

    /**
     * Fábrica de reglas del tipo "X % si el total supera Y".
     *
     * @param umbral     el total debe ser estrictamente mayor que este valor
     * @param porcentaje porcentaje en decimal (0.15 = 15 %)
     * @return regla creada con una expresión lambda
     */
    static ReglaDescuento porcentajeSiSupera(double umbral, double porcentaje) {
        if (porcentaje < 0 || porcentaje > 1) {
            throw new IllegalArgumentException("El porcentaje debe estar entre 0 y 1.");
        }
        return total -> total > umbral ? total * porcentaje : 0.0;
    }
}
