package cafeteria.modelo;

/**
 * Comida de la cafetería. Hereda de {@link Producto}; si es para llevar
 * se suma el costo del empaque.
 */
public class Comida extends Producto {

    /** Costo fijo del empaque para llevar. */
    public static final double COSTO_EMPAQUE = 0.50;

    private final boolean vegetariana;
    private final boolean paraLlevar;

    public Comida(String codigo, String nombre, double precioBase,
                  boolean vegetariana, boolean paraLlevar) {
        super(codigo, nombre, precioBase);
        this.vegetariana = vegetariana;
        this.paraLlevar = paraLlevar;
    }

    /** Precio = precio base + empaque (solo si es para llevar). */
    @Override
    public double calcularPrecio() {
        return getPrecioBase() + (paraLlevar ? COSTO_EMPAQUE : 0.0);
    }

    @Override
    public String getCategoria() {
        return "Comida";
    }

    @Override
    public String getDescripcion() {
        StringBuilder sb = new StringBuilder(getNombre());
        if (vegetariana) {
            sb.append(" [vegetariana]");
        }
        if (paraLlevar) {
            sb.append(" (para llevar)");
        }
        return sb.toString();
    }

    public boolean isVegetariana() {
        return vegetariana;
    }

    public boolean isParaLlevar() {
        return paraLlevar;
    }
}
