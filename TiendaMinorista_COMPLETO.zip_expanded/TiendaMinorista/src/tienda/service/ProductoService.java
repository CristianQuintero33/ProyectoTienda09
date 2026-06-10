package tienda.service;

import tienda.dao.ProductoDAO;
import tienda.model.Producto;
import tienda.util.LogUtil;

import java.util.List;

/**
 * Servicio de Productos. Contiene la lógica de negocio.
 * Unidad 4 - Patrón Service, separación de responsabilidades
 */
public class ProductoService {
    private final ProductoDAO dao = new ProductoDAO();

    public boolean registrarProducto(Producto p) {
        if (p.getCodigo() == null || p.getCodigo().isBlank()) {
            LogUtil.error("Código de producto vacío");
            return false;
        }
        if (p.getPrecioVenta() <= 0) {
            LogUtil.error("Precio de venta inválido: " + p.getPrecioVenta());
            return false;
        }
        if (dao.buscarPorCodigo(p.getCodigo()) != null) {
            LogUtil.error("Producto ya existe: " + p.getCodigo());
            return false;
        }
        return dao.insertar(p);
    }

    public boolean modificarProducto(Producto p) {
        if (dao.buscarPorCodigo(p.getCodigo()) == null) {
            LogUtil.error("Producto no encontrado: " + p.getCodigo());
            return false;
        }
        return dao.actualizar(p);
    }

    public boolean inactivarProducto(String codigo) {
        return dao.inactivar(codigo);
    }

    public Producto buscar(String codigo) {
        return dao.buscarPorCodigo(codigo);
    }

    public List<Producto> listarTodos() {
        return dao.listarTodos();
    }

    public List<Producto> productosStockBajo() {
        List<Producto> bajos = dao.listarStockBajoMinimo();
        if (!bajos.isEmpty()) {
            LogUtil.advertencia("Hay " + bajos.size() + " producto(s) con stock bajo mínimo.");
        }
        return bajos;
    }

    public boolean descontarStock(String codigo, int cantidad) {
        Producto p = dao.buscarPorCodigo(codigo);
        if (p == null) return false;
        if (p.getStockActual() < cantidad) {
            LogUtil.error("Stock insuficiente para: " + codigo);
            return false;
        }
        return dao.actualizarStock(codigo, p.getStockActual() - cantidad);
    }

    public boolean aumentarStock(String codigo, int cantidad) {
        Producto p = dao.buscarPorCodigo(codigo);
        if (p == null) return false;
        return dao.actualizarStock(codigo, p.getStockActual() + cantidad);
    }
}
