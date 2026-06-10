package tienda.model;

/**
 * Modelo de Producto.
 * Hereda de EntidadBase e implementa IGestionable.
 * Unidad 3 - Herencia, Polimorfismo
 */
public class Producto extends EntidadBase implements IGestionable {
    private String categoria;
    private double precioCompra;
    private double precioVenta;
    private int stockActual;
    private int stockMinimo;
    private int stockMaximo;

    public Producto(String codigo, String nombre, String categoria,
                    double precioCompra, double precioVenta,
                    int stockActual, int stockMinimo, int stockMaximo) {
        super(codigo, nombre);
        this.categoria = categoria;
        this.precioCompra = precioCompra;
        this.precioVenta = precioVenta;
        this.stockActual = stockActual;
        this.stockMinimo = stockMinimo;
        this.stockMaximo = stockMaximo;
    }

    // Implementación polimórfica
    @Override
    public String mostrarResumen() {
        return "Producto: " + nombre + " | Stock: " + stockActual +
               " | Precio Venta: $" + String.format("%.0f", precioVenta);
    }

    @Override
    public void registrar() { System.out.println("Producto registrado: " + nombre); }
    @Override
    public void modificar() { System.out.println("Producto modificado: " + nombre); }
    @Override
    public void inactivar() { this.activo = false; System.out.println("Producto inactivado: " + nombre); }
    @Override
    public String obtenerInfo() { return mostrarResumen(); }

    public boolean stockBajoMinimo() { return stockActual < stockMinimo; }

    // Getters y Setters
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public double getPrecioCompra() { return precioCompra; }
    public void setPrecioCompra(double precioCompra) { this.precioCompra = precioCompra; }
    public double getPrecioVenta() { return precioVenta; }
    public void setPrecioVenta(double precioVenta) { this.precioVenta = precioVenta; }
    public int getStockActual() { return stockActual; }
    public void setStockActual(int stockActual) { this.stockActual = stockActual; }
    public int getStockMinimo() { return stockMinimo; }
    public void setStockMinimo(int stockMinimo) { this.stockMinimo = stockMinimo; }
    public int getStockMaximo() { return stockMaximo; }
    public void setStockMaximo(int stockMaximo) { this.stockMaximo = stockMaximo; }
}
