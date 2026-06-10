package tienda.util;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Utilidad para generar reportes en formato JSON.
 * Unidad 2 - Archivos JSON (Tema 6)
 * No usa librerías externas: construye el JSON manualmente.
 */
public class JsonUtil {

    /**
     * Genera el reporte financiero diario en formato JSON.
     */
    public static void generarResumenDiario(double totalVentas, double totalCompras,
                                             Map<String, Double> ventasPorFormaPago,
                                             List<String[]> productosMasVendidos) {
        String fecha = LocalDate.now().toString();
        double utilidadBruta = totalVentas - totalCompras;
        double ivaGenerado = totalVentas * 0.19;
        double ivaDescontable = totalCompras * 0.19;

        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"fecha\": \"").append(fecha).append("\",\n");
        sb.append("  \"total_ventas\": ").append(String.format("%.0f", totalVentas)).append(",\n");
        sb.append("  \"total_compras\": ").append(String.format("%.0f", totalCompras)).append(",\n");
        sb.append("  \"utilidad_bruta\": ").append(String.format("%.0f", utilidadBruta)).append(",\n");

        // Ventas por forma de pago
        sb.append("  \"ventas_por_forma_pago\": [\n");
        int i = 0;
        for (Map.Entry<String, Double> entry : ventasPorFormaPago.entrySet()) {
            sb.append("    {\"tipo\": \"").append(entry.getKey())
              .append("\", \"valor\": ").append(String.format("%.0f", entry.getValue()))
              .append("}");
            if (++i < ventasPorFormaPago.size()) sb.append(",");
            sb.append("\n");
        }
        sb.append("  ],\n");

        // Productos más vendidos
        sb.append("  \"productos_mas_vendidos\": [\n");
        for (int j = 0; j < productosMasVendidos.size(); j++) {
            String[] p = productosMasVendidos.get(j);
            sb.append("    {\"codigo\": \"").append(p[0])
              .append("\", \"nombre\": \"").append(p[1])
              .append("\", \"cantidad_vendida\": ").append(p[2]).append("}");
            if (j < productosMasVendidos.size() - 1) sb.append(",");
            sb.append("\n");
        }
        sb.append("  ],\n");

        // Resumen contable
        sb.append("  \"resumen_contable\": {\n");
        sb.append("    \"ingresos\": ").append(String.format("%.0f", totalVentas)).append(",\n");
        sb.append("    \"egresos\": ").append(String.format("%.0f", totalCompras)).append(",\n");
        sb.append("    \"iva_generado\": ").append(String.format("%.0f", ivaGenerado)).append(",\n");
        sb.append("    \"iva_descontable\": ").append(String.format("%.0f", ivaDescontable)).append("\n");
        sb.append("  }\n");
        sb.append("}");

        String nombreArchivo = "reporte_" + fecha + ".json";
        try (PrintWriter pw = new PrintWriter(new FileWriter(nombreArchivo))) {
            pw.print(sb.toString());
            LogUtil.info("Reporte JSON generado: " + nombreArchivo);
        } catch (IOException e) {
            LogUtil.error("Error generando JSON: " + e.getMessage());
        }
    }
}
