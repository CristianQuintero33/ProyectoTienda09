package tienda.service;

import tienda.dao.ProveedorDAO;
import tienda.model.Proveedor;
import tienda.util.LogUtil;

import java.util.List;

/**
 * Servicio de Proveedores.
 * Unidad 4 - Patrón Service
 */
public class ProveedorService {
    private final ProveedorDAO dao = new ProveedorDAO();

    public boolean registrarProveedor(Proveedor p) {
        if (p.getCodigo() == null || p.getCodigo().isBlank()) {
            LogUtil.error("Código de proveedor vacío");
            return false;
        }
        if (dao.buscarPorCodigo(p.getCodigo()) != null) {
            LogUtil.error("Proveedor ya existe: " + p.getCodigo());
            return false;
        }
        return dao.insertar(p);
    }

    public boolean modificarProveedor(Proveedor p) {
        if (dao.buscarPorCodigo(p.getCodigo()) == null) {
            LogUtil.error("Proveedor no encontrado: " + p.getCodigo());
            return false;
        }
        return dao.actualizar(p);
    }

    public boolean inactivarProveedor(String codigo) {
        return dao.inactivar(codigo);
    }

    public Proveedor buscar(String codigo) {
        return dao.buscarPorCodigo(codigo);
    }

    public List<Proveedor> listarTodos() {
        return dao.listarTodos();
    }
}
