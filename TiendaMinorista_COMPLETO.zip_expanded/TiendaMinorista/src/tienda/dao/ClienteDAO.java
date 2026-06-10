package tienda.dao;

import tienda.model.Cliente;
import tienda.util.Conexion;
import tienda.util.LogUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO de Cliente.
 * Unidad 2 - Interacciones con base de datos
 * Unidad 4 - Patrón DAO
 */
public class ClienteDAO {

    public boolean insertar(Cliente c) {
        String sql = "INSERT INTO clientes VALUES (?,?,?,?,?,?,?,1)";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, c.getCodigo());
            ps.setString(2, c.getNombre());
            ps.setString(3, c.getTipoIdentificacion());
            ps.setString(4, c.getNumeroIdentificacion());
            ps.setString(5, c.getDireccion());
            ps.setString(6, c.getTelefono());
            ps.setString(7, c.getTipoCliente());
            ps.executeUpdate();
            LogUtil.info("Cliente insertado: " + c.getCodigo());
            return true;
        } catch (SQLException e) {
            LogUtil.error("Error insertando cliente: " + e.getMessage());
            return false;
        }
    }

    public boolean actualizar(Cliente c) {
        String sql = "UPDATE clientes SET nombre=?, tipo_identificacion=?, " +
                     "numero_identificacion=?, direccion=?, telefono=?, tipo_cliente=? " +
                     "WHERE codigo=?";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getTipoIdentificacion());
            ps.setString(3, c.getNumeroIdentificacion());
            ps.setString(4, c.getDireccion());
            ps.setString(5, c.getTelefono());
            ps.setString(6, c.getTipoCliente());
            ps.setString(7, c.getCodigo());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            LogUtil.error("Error actualizando cliente: " + e.getMessage());
            return false;
        }
    }

    public boolean inactivar(String codigo) {
        String sql = "UPDATE clientes SET activo=0 WHERE codigo=?";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            LogUtil.error("Error inactivando cliente: " + e.getMessage());
            return false;
        }
    }

    public Cliente buscarPorCodigo(String codigo) {
        String sql = "SELECT * FROM clientes WHERE codigo=?";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, codigo);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapear(rs);
        } catch (SQLException e) {
            LogUtil.error("Error buscando cliente: " + e.getMessage());
        }
        return null;
    }

    public List<Cliente> listarTodos() {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT * FROM clientes WHERE activo=1 ORDER BY nombre";
        try (Statement st = Conexion.getConexion().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            LogUtil.error("Error listando clientes: " + e.getMessage());
        }
        return lista;
    }

    private Cliente mapear(ResultSet rs) throws SQLException {
        return new Cliente(
            rs.getString("codigo"),
            rs.getString("nombre"),
            rs.getString("tipo_identificacion"),
            rs.getString("numero_identificacion"),
            rs.getString("direccion"),
            rs.getString("telefono"),
            rs.getString("tipo_cliente")
        );
    }
}
