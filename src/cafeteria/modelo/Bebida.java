package cafeteria.modelo;

/**
 * Bebida de la cafetería. Hereda de {@link Producto} y calcula su precio
 * según el tamaño elegido.
 */
public class Bebida extends Producto {

    private final Tamano tamano;
    private final boolean caliente;

    public Bebida(String codigo, String nombre, double precioBase,
                  Tamano tamano, boolean caliente) {
        super(codigo, nombre, precioBase);
        if (tamano == null) {
            throw new IllegalArgumentException("El tamaño de la bebida es obligatorio.");
        }
        this.tamano = tamano;
        this.caliente = caliente;
    }

    /** Precio = precio base x factor del tamaño. */
    @Override
    public double calcularPrecio() {
        return getPrecioBase() * tamano.getFactor();
    }

    @Override
    public String getCategoria() {
        return "Bebida";
    }

    @Override
    public String getDescripcion() {
        String temperatura = caliente ? " (caliente)" : " (fría)";
        return getNombre() + " " + tamano.getEtiqueta() + temperatura;
    }

    public Tamano getTamano() {
        return tamano;
    }

    public boolean isCaliente() {
        return caliente;
    }
}
