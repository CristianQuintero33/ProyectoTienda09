package tienda.model;

/**
 * Compra hereda de DocumentoComercial.
 * Unidad 3 - Herencia, Polimorfismo
 */
public class Compra extends DocumentoComercial {
    private String codigoProveedor;
    private String nombreProveedor;

    public Compra(String numeroFactura, String codigoProveedor, String nombreProveedor) {
        super(numeroFactura);
        this.codigoProveedor = codigoProveedor;
        this.nombreProveedor = nombreProveedor;
    }

    @Override
    public String getTipoDocumento() { return "COMPRA"; }

    @Override
    public String mostrarResumen() {
        return "Compra #" + numeroFactura + " | Proveedor: " + nombreProveedor +
               " | Total: $" + String.format("%.0f", total) +
               " | Fecha: " + getFechaFormateada();
    }

    public String getCodigoProveedor() { return codigoProveedor; }
    public String getNombreProveedor() { return nombreProveedor; }
}
