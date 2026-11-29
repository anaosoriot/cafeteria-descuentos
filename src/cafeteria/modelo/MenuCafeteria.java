package cafeteria.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Productos que ofrece la cafetería. Mezcla bebidas y comidas en una sola
 * lista de {@link Producto} (polimorfismo).
 */
public final class MenuCafeteria {

    private MenuCafeteria() {
        // Clase de utilidad: no se instancia.
    }

    public static List<Producto> productosDisponibles() {
        List<Producto> menu = new ArrayList<>();
        menu.add(new Bebida("B01", "Café americano", 2.50, Tamano.MEDIANO, true));
        menu.add(new Bebida("B02", "Capuchino", 3.00, Tamano.GRANDE, true));
        menu.add(new Bebida("B03", "Limonada natural", 2.00, Tamano.PEQUENO, false));
        menu.add(new Comida("C01", "Croissant de mantequilla", 3.00, true, false));
        menu.add(new Comida("C02", "Sándwich de pollo", 6.50, false, true));
        menu.add(new Comida("C03", "Ensalada de la casa", 5.00, true, false));
        return Collections.unmodifiableList(menu);
    }
}
