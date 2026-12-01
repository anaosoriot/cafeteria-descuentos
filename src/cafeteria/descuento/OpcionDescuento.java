package cafeteria.descuento;

/**
 * Asocia un nombre legible con una {@link ReglaDescuento}. Es lo que se
 * muestra en la lista desplegable de la interfaz gráfica.
 */
public final class OpcionDescuento {

    private final String nombre;
    private final ReglaDescuento regla;

    public OpcionDescuento(String nombre, ReglaDescuento regla) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la opción es obligatorio.");
        }
        if (regla == null) {
            throw new IllegalArgumentException("La regla de descuento es obligatoria.");
        }
        this.nombre = nombre;
        this.regla = regla;
    }

    public String getNombre() {
        return nombre;
    }

    public ReglaDescuento getRegla() {
        return regla;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
