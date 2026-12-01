package cafeteria.modelo;

/**
 * Tamaños disponibles para las bebidas, con el factor que multiplica
 * el precio base.
 */
public enum Tamano {

    PEQUENO("pequeño", 1.0),
    MEDIANO("mediano", 1.2),
    GRANDE("grande", 1.4);

    private final String etiqueta;
    private final double factor;

    Tamano(String etiqueta, double factor) {
        this.etiqueta = etiqueta;
        this.factor = factor;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public double getFactor() {
        return factor;
    }
}
