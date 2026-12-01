package cafeteria.descuento;

import java.time.LocalDateTime;

/**
 * Resultado inmutable de aplicar una regla de descuento a un monto.
 */
public final class ResultadoDescuento {

    private final double montoOriginal;
    private final double descuento;
    private final double montoFinal;
    private final String nombreRegla;
    private final LocalDateTime fecha;

    public ResultadoDescuento(double montoOriginal, double descuento, double montoFinal,
                              String nombreRegla, LocalDateTime fecha) {
        this.montoOriginal = montoOriginal;
        this.descuento = descuento;
        this.montoFinal = montoFinal;
        this.nombreRegla = nombreRegla;
        this.fecha = fecha;
    }

    public double getMontoOriginal() {
        return montoOriginal;
    }

    public double getDescuento() {
        return descuento;
    }

    public double getMontoFinal() {
        return montoFinal;
    }

    public String getNombreRegla() {
        return nombreRegla;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    /** @return porcentaje efectivo de descuento (0 a 100) */
    public double getPorcentajeAplicado() {
        return montoOriginal == 0 ? 0.0 : (descuento / montoOriginal) * 100.0;
    }

    public boolean tieneDescuento() {
        return descuento > 0;
    }
}
