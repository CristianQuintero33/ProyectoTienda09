package tienda.model;

import java.time.LocalDate;

/**
 * Movimiento contable bajo principio de partida doble.
 * Unidad 2 - Se persiste en BD
 */
public class MovimientoContable {
    private String codigoTransaccion;
    private LocalDate fecha;
    private String tipoMovimiento; // INGRESO / EGRESO
    private String cuentaContable;
    private double valor;
    private String descripcion;

    public MovimientoContable(String codigoTransaccion, String tipoMovimiento,
                               String cuentaContable, double valor, String descripcion) {
        this.codigoTransaccion = codigoTransaccion;
        this.fecha = LocalDate.now();
        this.tipoMovimiento = tipoMovimiento;
        this.cuentaContable = cuentaContable;
        this.valor = valor;
        this.descripcion = descripcion;
    }

    @Override
    public String toString() {
        return fecha + " | " + tipoMovimiento + " | " + cuentaContable +
               " | $" + String.format("%.0f", valor) + " | " + descripcion;
    }

    public String getCodigoTransaccion() { return codigoTransaccion; }
    public LocalDate getFecha() { return fecha; }
    public String getTipoMovimiento() { return tipoMovimiento; }
    public String getCuentaContable() { return cuentaContable; }
    public double getValor() { return valor; }
    public String getDescripcion() { return descripcion; }
}
