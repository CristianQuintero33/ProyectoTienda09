package tienda.model;

/**
 * Venta hereda de DocumentoComercial.
 * Unidad 3 - Herencia, Polimorfismo
 */
public class Venta extends DocumentoComercial {
    private String codigoCliente;
    private String nombreCliente;
    private String formaPago; // Efectivo, Transferencia, Tarjeta, Crédito

    public Venta(String numeroFactura, String codigoCliente,
                 String nombreCliente, String formaPago) {
        super(numeroFactura);
        this.codigoCliente = codigoCliente;
        this.nombreCliente = nombreCliente;
        this.formaPago = formaPago;
    }

    @Override
    public String getTipoDocumento() { return "VENTA"; }

    @Override
    public String mostrarResumen() {
        return "Venta #" + numeroFactura + " | Cliente: " + nombreCliente +
               " | Total: $" + String.format("%.0f", total) +
               " | Pago: " + formaPago + " | Fecha: " + getFechaFormateada();
    }

    public String getCodigoCliente() { return codigoCliente; }
    public String getNombreCliente() { return nombreCliente; }
    public String getFormaPago() { return formaPago; }
    public void setFormaPago(String formaPago) { this.formaPago = formaPago; }
}
