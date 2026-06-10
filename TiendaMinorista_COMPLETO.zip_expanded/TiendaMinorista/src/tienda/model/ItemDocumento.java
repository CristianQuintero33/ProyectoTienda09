package tienda.model;

/** Ítem dentro de una venta o compra */
public class ItemDocumento {
    private String codigoProducto;
    private String nombreProducto;
    private int cantidad;
    private double precioUnitario;

    public ItemDocumento(String codigoProducto, String nombreProducto,
                         int cantidad, double precioUnitario) {
        this.codigoProducto = codigoProducto;
        this.nombreProducto = nombreProducto;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
    }

    public double getSubtotal() { return cantidad * precioUnitario; }

    public String getCodigoProducto() { return codigoProducto; }
    public String getNombreProducto() { return nombreProducto; }
    public int getCantidad() { return cantidad; }
    public double getPrecioUnitario() { return precioUnitario; }

    @Override
    public String toString() {
        return nombreProducto + " x" + cantidad + " @ $" +
               String.format("%.0f", precioUnitario) + " = $" +
               String.format("%.0f", getSubtotal());
    }
}
