package cafeteria.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

/**
 * Utilidades para redondear y mostrar valores monetarios.
 */
public final class FormatoMoneda {

    private FormatoMoneda() {
        // Clase de utilidad: no se instancia.
    }

    /** Redondea a 2 decimales con redondeo comercial (HALF_UP). */
    public static double redondear(double valor) {
        return BigDecimal.valueOf(valor).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    /** Formatea un valor como moneda, por ejemplo {@code $1,234.50}. */
    public static String formatear(double valor) {
        return String.format(Locale.US, "$%,.2f", valor);
    }
}
