package cafeteria.modelo;

/**
 * Línea de un pedido: un producto y la cantidad solicitada.
 */
public class ItemPedido {

    private final Producto producto;
    private final int cantidad;

    public ItemPedido(Producto producto, int cantidad) {
        if (producto == null) {
            throw new IllegalArgumentException("El producto es obligatorio.");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        }
        this.producto = producto;
        this.cantidad = cantidad;
    }

    /** Subtotal = precio polimórfico del producto x cantidad. */
    public double getSubtotal() {
        return producto.calcularPrecio() * cantidad;
    }

    public Producto getProducto() {
        return producto;
    }

    public int getCantidad() {
        return cantidad;
    }
}
