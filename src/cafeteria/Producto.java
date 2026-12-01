package cafeteria.modelo;

import cafeteria.util.FormatoMoneda;

/**
 * Clase base abstracta de todos los productos que vende la cafetería.
 * <p>
 * Define el estado común (código, nombre y precio base) y deja a cada
 * subclase la responsabilidad de calcular su precio de venta
 * ({@link #calcularPrecio()}), lo que permite tratar a bebidas y comidas
 * de forma polimórfica.
 * </p>
 */
public abstract class Producto {

    private final String codigo;
    private final String nombre;
    private final double precioBase;

    protected Producto(String codigo, String nombre, double precioBase) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El código del producto es obligatorio.");
        }
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del producto es obligatorio.");
        }
        if (precioBase < 0) {
            throw new IllegalArgumentException("El precio base no puede ser negativo.");
        }
        this.codigo = codigo.trim();
        this.nombre = nombre.trim();
        this.precioBase = precioBase;
    }

    /**
     * Precio de venta del producto. Cada subclase lo calcula de forma
     * distinta (polimorfismo).
     *
     * @return precio final unitario del producto
     */
    public abstract double calcularPrecio();

    /**
     * @return categoría del producto (por ejemplo "Bebida" o "Comida")
     */
    public abstract String getCategoria();

    /**
     * Descripción legible del producto. Las subclases la amplían con sus
     * propios atributos.
     *
     * @return descripción del producto
     */
    public String getDescripcion() {
        return nombre;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public double getPrecioBase() {
        return precioBase;
    }

    @Override
    public String toString() {
        return getCategoria() + ": " + getDescripcion()
                + " - " + FormatoMoneda.formatear(calcularPrecio());
    }
}
