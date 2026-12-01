package cafeteria.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Pedido de un cliente. Agrupa los ítems y calcula el total usando
 * streams (programación funcional).
 */
public class Pedido {

    private final List<ItemPedido> items = new ArrayList<>();

    public void agregar(Producto producto, int cantidad) {
        items.add(new ItemPedido(producto, cantidad));
    }

    /**
     * Total del pedido sin descuento. Recorre los ítems con un stream y
     * suma los subtotales (cada producto calcula su precio de forma
     * polimórfica).
     *
     * @return total bruto del pedido
     */
    public double calcularTotal() {
        return items.stream()
                .mapToDouble(ItemPedido::getSubtotal)
                .sum();
    }

    public List<ItemPedido> getItems() {
        return Collections.unmodifiableList(items);
    }

    public boolean estaVacio() {
        return items.isEmpty();
    }

    public void limpiar() {
        items.clear();
    }
}
