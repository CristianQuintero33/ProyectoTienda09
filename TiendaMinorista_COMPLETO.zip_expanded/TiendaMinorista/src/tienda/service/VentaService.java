package tienda.service;

import tienda.dao.VentaDAO;
import tienda.model.ItemDocumento;
import tienda.model.MovimientoContable;
import tienda.model.Venta;
import tienda.util.LogUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * Servicio de Ventas. Orquesta la lógica de negocio de una venta completa.
 * Unidad 4 - Patrón Service, interacción entre capas
 */
public class VentaService {
    private final VentaDAO ventaDAO = new VentaDAO();
    private final ProductoService productoService = new ProductoService();
    private final ContabilidadService contabilidadService = new ContabilidadService();

    private static int contadorFacturas = 1;

    public String generarNumeroFactura() {
        return "FAC-" + String.format("%04d", contadorFacturas++);
    }

    /**
     * Registra una venta completa:
     * 1. Valida stock de cada producto
     * 2. Registra la venta en BD
     * 3. Descuenta stock automáticamente
     * 4. Genera movimientos contables (partida doble)
     */
    public boolean registrarVenta(Venta venta) {
        // 1. Validar stock
        for (ItemDocumento item : venta.getItems()) {
            if (!productoService.descontarStock(item.getCodigoProducto(), item.getCantidad())) {
                LogUtil.error("No se pudo descontar stock del producto: " + item.getCodigoProducto());
                return false;
            }
        }

        // 2. Registrar en BD
        if (!ventaDAO.insertar(venta)) return false;

        // 3. Generar movimientos contables (partida doble)
        List<MovimientoContable> movimientos = new ArrayList<>();
        movimientos.add(new MovimientoContable(
            "MC-" + venta.getNumeroFactura() + "-D",
            "INGRESO", "Caja/Bancos", venta.getTotal(),
            "Venta #" + venta.getNumeroFactura() + " - " + venta.getNombreCliente()
        ));
        movimientos.add(new MovimientoContable(
            "MC-" + venta.getNumeroFactura() + "-C1",
            "INGRESO", "Ingresos por ventas", venta.getTotal(),
            "Venta #" + venta.getNumeroFactura()
        ));
        if (venta.getIva() > 0) {
            movimientos.add(new MovimientoContable(
                "MC-" + venta.getNumeroFactura() + "-C2",
                "INGRESO", "IVA generado", venta.getIva(),
                "IVA venta #" + venta.getNumeroFactura()
            ));
        }
        contabilidadService.registrarMovimientos(movimientos);

        LogUtil.info("Venta completada: " + venta.getNumeroFactura() +
                     " Total: $" + String.format("%.0f", venta.getTotal()));
        return true;
    }

    public boolean anularVenta(String numeroFactura) {
        LogUtil.advertencia("Anulando venta: " + numeroFactura);
        return ventaDAO.anular(numeroFactura);
    }

    public List<Venta> consultarPorFecha(String fecha) {
        return ventaDAO.listarPorFecha(fecha);
    }

    public List<Venta> consultarHistorialCliente(String codigoCliente) {
        return ventaDAO.listarPorCliente(codigoCliente);
    }

    public List<Venta> listarTodas() {
        return ventaDAO.listarTodas();
    }
}
