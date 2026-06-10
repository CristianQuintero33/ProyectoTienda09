package tienda.service;

import tienda.dao.ClienteDAO;
import tienda.model.Cliente;
import tienda.util.LogUtil;

import java.util.List;

/**
 * Servicio de Clientes.
 * Unidad 4 - Patrón Service
 */
public class ClienteService {
    private final ClienteDAO dao = new ClienteDAO();

    public boolean registrarCliente(Cliente c) {
        if (c.getCodigo() == null || c.getCodigo().isBlank()) {
            LogUtil.error("Código de cliente vacío");
            return false;
        }
        if (dao.buscarPorCodigo(c.getCodigo()) != null) {
            LogUtil.error("Cliente ya existe: " + c.getCodigo());
            return false;
        }
        return dao.insertar(c);
    }

    public boolean modificarCliente(Cliente c) {
        return dao.actualizar(c);
    }

    public boolean inactivarCliente(String codigo) {
        return dao.inactivar(codigo);
    }

    public Cliente buscar(String codigo) {
        return dao.buscarPorCodigo(codigo);
    }

    public List<Cliente> listarTodos() {
        return dao.listarTodos();
    }
}
