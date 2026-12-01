package cafeteria.util;

/**
 * Convierte el texto que escribe el usuario en un monto numérico válido.
 * Acepta "20", "20.5", "20,5" y "$ 20".
 */
public final class ConversorMonto {

    private ConversorMonto() {
        // Clase de utilidad: no se instancia.
    }

    /**
     * @param texto texto ingresado en el JTextField
     * @return monto mayor o igual a cero
     * @throws NumberFormatException si el texto está vacío, no es numérico o es negativo
     */
    public static double convertir(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new NumberFormatException("Ingrese el monto total del pedido.");
        }
        String limpio = texto.trim().replace("$", "").replace(" ", "").replace(',', '.');
        double monto;
        try {
            monto = Double.parseDouble(limpio);
        } catch (NumberFormatException e) {
            throw new NumberFormatException("\"" + texto.trim()
                    + "\" no es un monto válido. Use solo números, por ejemplo 25.50");
        }
        if (Double.isNaN(monto) || Double.isInfinite(monto)) {
            throw new NumberFormatException("El monto ingresado no es un número válido.");
        }
        if (monto < 0) {
            throw new NumberFormatException("El monto no puede ser negativo.");
        }
        return monto;
    }
}
