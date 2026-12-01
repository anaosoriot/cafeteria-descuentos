package cafeteria.descuento;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Catálogo de reglas de descuento de la cafetería, todas escritas como
 * expresiones lambda sobre la interfaz funcional {@link ReglaDescuento}.
 * <p>
 * Para añadir una promoción nueva basta con agregar una línea en
 * {@link #opcionesDisponibles()}: no se modifica ninguna otra clase
 * (principio abierto/cerrado).
 * </p>
 */
public final class CatalogoDescuentos {

    /** Monto a partir del cual aplica la regla principal (estrictamente mayor). */
    public static final double UMBRAL_PRINCIPAL = 10.0;

    /** Porcentaje de la regla principal: 15 %. */
    public static final double PORCENTAJE_PRINCIPAL = 0.15;

    /**
     * Regla principal pedida en la actividad, escrita como expresión lambda:
     * si el total es mayor que $10 se aplica el 15 % de descuento; si no, el 0 %.
     */
    public static final ReglaDescuento DESCUENTO_15_SI_SUPERA_10 =
            total -> total > UMBRAL_PRINCIPAL ? total * PORCENTAJE_PRINCIPAL : 0.0;

    /** Happy hour: 20 % si el total supera $25 (creada con la fábrica de lambdas). */
    public static final ReglaDescuento HAPPY_HOUR =
            ReglaDescuento.porcentajeSiSupera(25.0, 0.20);

    /** Cliente frecuente: $2 fijos de descuento si el total es de $8 o más. */
    public static final ReglaDescuento CLIENTE_FRECUENTE =
            total -> total >= 8.0 ? Math.min(2.0, total) : 0.0;

    private CatalogoDescuentos() {
        // Clase de utilidad: no se instancia.
    }

    /**
     * @return opciones que se muestran en la interfaz; la primera es la regla principal
     */
    public static List<OpcionDescuento> opcionesDisponibles() {
        List<OpcionDescuento> opciones = new ArrayList<>();
        opciones.add(new OpcionDescuento("15 % si el total supera $10 (regla principal)",
                DESCUENTO_15_SI_SUPERA_10));
        opciones.add(new OpcionDescuento("Happy hour: 20 % si el total supera $25",
                HAPPY_HOUR));
        opciones.add(new OpcionDescuento("Cliente frecuente: $2 desde $8",
                CLIENTE_FRECUENTE));
        opciones.add(new OpcionDescuento("Mejor oferta (el mayor de los tres)",
                DESCUENTO_15_SI_SUPERA_10
                        .mejorCon(HAPPY_HOUR)
                        .mejorCon(CLIENTE_FRECUENTE)));
        opciones.add(new OpcionDescuento("Sin descuento", ReglaDescuento.sinDescuento()));
        return Collections.unmodifiableList(opciones);
    }
}
