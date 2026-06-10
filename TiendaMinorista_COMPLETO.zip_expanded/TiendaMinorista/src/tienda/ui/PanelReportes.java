package tienda.ui;

import tienda.model.Producto;
import tienda.model.Venta;
import tienda.service.ProductoService;
import tienda.service.VentaService;
import tienda.util.JsonUtil;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * Panel de reportes del sistema.
 * Unidad 2 - Genera archivos JSON y TXT
 * Unidad 1 - GUI
 */
public class PanelReportes extends JPanel {

    private final VentaService ventaService       = new VentaService();
    private final ProductoService productoService = new ProductoService();
    private JTextArea areaReporte;

    public PanelReportes() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titulo = new JLabel("📊 Reportes del Sistema");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        add(titulo, BorderLayout.NORTH);

        // Botones de reportes
        JPanel botones = new JPanel(new GridLayout(2, 3, 8, 8));
        botones.setBorder(BorderFactory.createTitledBorder("Generar Reportes"));

        crearBoton(botones, "📋 Todas las Ventas",        this::reporteVentas);
        crearBoton(botones, "⚠️ Stock Bajo Mínimo",       this::reporteStockBajo);
        crearBoton(botones, "💰 Resumen Financiero",      this::reporteFinanciero);
        crearBoton(botones, "📄 Exportar JSON Hoy",       this::exportarJSON);
        crearBoton(botones, "🏷️ Productos por Categoría", this::reporteCategorias);
        crearBoton(botones, "🔄 Limpiar",                 () -> areaReporte.setText(""));

        add(botones, BorderLayout.WEST);

        areaReporte = new JTextArea();
        areaReporte.setEditable(false);
        areaReporte.setFont(new Font("Monospaced", Font.PLAIN, 12));
        areaReporte.setBackground(new Color(248, 249, 250));
        add(new JScrollPane(areaReporte), BorderLayout.CENTER);
    }

    private void crearBoton(JPanel panel, String texto, Runnable accion) {
        JButton btn = new JButton(texto);
        btn.addActionListener(e -> accion.run());
        panel.add(btn);
    }

    private void reporteVentas() {
        List<Venta> ventas = ventaService.listarTodas();
        StringBuilder sb = new StringBuilder("═══ REPORTE DE VENTAS ═══\n\n");
        double totalGeneral = 0;
        for (Venta v : ventas) {
            sb.append(v.mostrarResumen()).append("\n");
            totalGeneral += v.getTotal();
        }
        sb.append("\n─────────────────────────────\n");
        sb.append(String.format("TOTAL GENERAL: $%.0f%n", totalGeneral));
        sb.append("Total de facturas: ").append(ventas.size()).append("\n");
        areaReporte.setText(sb.toString());
    }

    private void reporteStockBajo() {
        List<Producto> lista = productoService.productosStockBajo();
        StringBuilder sb = new StringBuilder("═══ PRODUCTOS CON STOCK BAJO MÍNIMO ═══\n\n");
        if (lista.isEmpty()) {
            sb.append("✅ Todos los productos tienen stock suficiente.");
        } else {
            for (Producto p : lista) {
                sb.append("⚠️ ").append(p.getNombre())
                  .append("\n   Stock actual: ").append(p.getStockActual())
                  .append(" | Mínimo: ").append(p.getStockMinimo())
                  .append(" | Faltante: ").append(p.getStockMinimo() - p.getStockActual())
                  .append("\n\n");
            }
        }
        areaReporte.setText(sb.toString());
    }

    private void reporteFinanciero() {
        List<Venta> ventas = ventaService.listarTodas();
        double totalVentas = ventas.stream().mapToDouble(Venta::getTotal).sum();
        double totalIVA    = ventas.stream().mapToDouble(Venta::getIva).sum();

        Map<String, Double> porFormaPago = new HashMap<>();
        for (Venta v : ventas) {
            porFormaPago.merge(v.getFormaPago(), v.getTotal(), Double::sum);
        }

        StringBuilder sb = new StringBuilder("═══ RESUMEN FINANCIERO ═══\n\n");
        sb.append(String.format("Total Ventas:    $%.0f%n", totalVentas));
        sb.append(String.format("IVA Generado:    $%.0f%n", totalIVA));
        sb.append(String.format("Número Facturas: %d%n", ventas.size()));
        sb.append("\nVentas por forma de pago:\n");
        porFormaPago.forEach((tipo, val) ->
            sb.append(String.format("  %-15s $%.0f%n", tipo, val)));
        areaReporte.setText(sb.toString());
    }

    private void reporteCategorias() {
        List<Producto> productos = productoService.listarTodos();
        Map<String, List<Producto>> porCategoria = new HashMap<>();
        for (Producto p : productos) {
            porCategoria.computeIfAbsent(p.getCategoria(), k -> new LinkedList<>()).add(p);
        }
        StringBuilder sb = new StringBuilder("═══ PRODUCTOS POR CATEGORÍA ═══\n\n");
        porCategoria.forEach((cat, lista) -> {
            sb.append("📂 ").append(cat == null || cat.isBlank() ? "Sin categoría" : cat).append("\n");
            for (Producto p : lista) {
                sb.append("   • ").append(p.getNombre())
                  .append(" | Stock: ").append(p.getStockActual())
                  .append(" | Precio: $").append(String.format("%.0f", p.getPrecioVenta()))
                  .append("\n");
            }
            sb.append("\n");
        });
        areaReporte.setText(sb.toString());
    }

    private void exportarJSON() {
        List<Venta> ventas = ventaService.listarTodas();
        double totalVentas = ventas.stream().mapToDouble(Venta::getTotal).sum();

        Map<String, Double> porFormaPago = new HashMap<>();
        for (Venta v : ventas) {
            porFormaPago.merge(v.getFormaPago(), v.getTotal(), Double::sum);
        }

        JsonUtil.generarResumenDiario(totalVentas, 0, porFormaPago, new LinkedList<>());
        JOptionPane.showMessageDialog(this,
            "Reporte JSON generado en la carpeta del proyecto.",
            "JSON Exportado", JOptionPane.INFORMATION_MESSAGE);
        areaReporte.setText("✅ Reporte JSON exportado exitosamente.\n" +
            "Busca el archivo reporte_" + java.time.LocalDate.now() + ".json en la raíz del proyecto.");
    }
}
