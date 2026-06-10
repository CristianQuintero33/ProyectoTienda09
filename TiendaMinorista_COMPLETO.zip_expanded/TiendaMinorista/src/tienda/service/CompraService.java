package tienda.service;

import tienda.dao.CompraDAO;
import tienda.model.Compra;
import tienda.model.ItemDocumento;
import tienda.model.MovimientoContable;
import tienda.util.LogUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * Servicio de Compras. Orquesta la lógica de negocio de una compra completa.
 * Unidad 4 - Patrón Service, interacción entre capas
 */
public class CompraService {
    private final CompraDAO compraDAO               = new CompraDAO();
    private final ProductoService productoService   = new ProductoService();
    private final ContabilidadService contabilidad  = new ContabilidadService();

    private static int contadorCompras = 1;

    public String generarNumeroFactura() {
        return "COM-" + String.format("%04d", contadorCompras++);
    }

    /**
     * Registra una compra completa:
     * 1. Registra la compra en BD
     * 2. Incrementa stock automáticamente de cada producto
     * 3. Genera movimientos contables (partida doble)
     */
    public boolean registrarCompra(Compra compra) {
        // 1. Registrar en BD
        if (!compraDAO.insertar(compra)) return false;

        // 2. Incrementar stock
        for (ItemDocumento item : compra.getItems()) {
            productoService.aumentarStock(item.getCodigoProducto(), item.getCantidad());
        }

        // 3. Movimientos contables (partida doble)
        List<MovimientoContable> movimientos = new ArrayList<>();
        movimientos.add(new MovimientoContable(
            "MC-" + compra.getNumeroFactura() + "-D1",
            "EGRESO", "Inventario", compra.getTotal(),
            "Compra #" + compra.getNumeroFactura() + " - " + compra.getNombreProveedor()
        ));
        if (compra.getIva() > 0) {
            movimientos.add(new MovimientoContable(
                "MC-" + compra.getNumeroFactura() + "-D2",
                "EGRESO", "IVA descontable", compra.getIva(),
                "IVA compra #" + compra.getNumeroFactura()
            ));
        }
        movimientos.add(new MovimientoContable(
            "MC-" + compra.getNumeroFactura() + "-C",
            "EGRESO", "Proveedores/Caja", compra.getTotal(),
            "Pago compra #" + compra.getNumeroFactura()
        ));
        contabilidad.registrarMovimientos(movimientos);

        LogUtil.info("Compra completada: " + compra.getNumeroFactura() +
                     " Total: $" + String.format("%.0f", compra.getTotal()));
        return true;
    }

    public List<Compra> listarTodas() {
        return compraDAO.listarTodas();
    }

    public List<Compra> listarPorProveedor(String codigoProveedor) {
        return compraDAO.listarPorProveedor(codigoProveedor);
    }
}
