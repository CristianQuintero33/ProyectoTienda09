package tienda.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase abstracta base para documentos comerciales.
 * Venta y Compra comparten esta estructura.
 * Unidad 3 - Herencia como mecanismo de reutilización
 */
public abstract class DocumentoComercial {
    protected String numeroFactura;
    protected LocalDateTime fechaHora;
    protected List<ItemDocumento> items;
    protected double total;
    protected double iva;
    protected boolean anulado;

    public DocumentoComercial(String numeroFactura) {
        this.numeroFactura = numeroFactura;
        this.fechaHora = LocalDateTime.now();
        this.items = new ArrayList<>();
        this.anulado = false;
    }

    public void agregarItem(ItemDocumento item) {
        items.add(item);
        calcularTotal();
    }

    public void calcularTotal() {
        total = items.stream().mapToDouble(ItemDocumento::getSubtotal).sum();
        iva = total * 0.19;
    }

    public void anular() { this.anulado = true; }

    public abstract String getTipoDocumento();
    public abstract String mostrarResumen();

    public String getFechaFormateada() {
        return fechaHora.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    public String getNumeroFactura() { return numeroFactura; }
    public double getTotal() { return total; }
    public double getIva() { return iva; }
    public List<ItemDocumento> getItems() { return items; }
    public boolean isAnulado() { return anulado; }
    public LocalDateTime getFechaHora() { return fechaHora; }
}
