package tienda.dao;

import tienda.model.Proveedor;
import tienda.util.Conexion;
import tienda.util.LogUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO de Proveedor.
 * Unidad 2 - Interacciones con base de datos (Tema 8)
 * Unidad 4 - Patrón DAO (Tema 13)
 */
public class ProveedorDAO {

    public boolean insertar(Proveedor p) {
        String sql = "INSERT INTO proveedores VALUES (?,?,?,?,?,?,1)";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, p.getCodigo());
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getNit());
            ps.setString(4, p.getDireccion());
            ps.setString(5, p.getTelefono());
            ps.setString(6, p.getCorreo());
            ps.executeUpdate();
            LogUtil.info("Proveedor insertado: " + p.getCodigo());
            return true;
        } catch (SQLException e) {
            LogUtil.error("Error insertando proveedor: " + e.getMessage());
            return false;
        }
    }

    public boolean actualizar(Proveedor p) {
        String sql = "UPDATE proveedores SET nombre=?, nit=?, direccion=?, telefono=?, correo=? WHERE codigo=?";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getNit());
            ps.setString(3, p.getDireccion());
            ps.setString(4, p.getTelefono());
            ps.setString(5, p.getCorreo());
            ps.setString(6, p.getCodigo());
            ps.executeUpdate();
            LogUtil.info("Proveedor actualizado: " + p.getCodigo());
            return true;
        } catch (SQLException e) {
            LogUtil.error("Error actualizando proveedor: " + e.getMessage());
            return false;
        }
    }

    public boolean inactivar(String codigo) {
        String sql = "UPDATE proveedores SET activo=0 WHERE codigo=?";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.executeUpdate();
            LogUtil.info("Proveedor inactivado: " + codigo);
            return true;
        } catch (SQLException e) {
            LogUtil.error("Error inactivando proveedor: " + e.getMessage());
            return false;
        }
    }

    public Proveedor buscarPorCodigo(String codigo) {
        String sql = "SELECT * FROM proveedores WHERE codigo=?";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, codigo);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapear(rs);
        } catch (SQLException e) {
            LogUtil.error("Error buscando proveedor: " + e.getMessage());
        }
        return null;
    }

    public List<Proveedor> listarTodos() {
        List<Proveedor> lista = new ArrayList<>();
        String sql = "SELECT * FROM proveedores WHERE activo=1 ORDER BY nombre";
        try (Statement st = Conexion.getConexion().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            LogUtil.error("Error listando proveedores: " + e.getMessage());
        }
        return lista;
    }

    private Proveedor mapear(ResultSet rs) throws SQLException {
        return new Proveedor(
            rs.getString("codigo"),
            rs.getString("nombre"),
            rs.getString("nit"),
            rs.getString("direccion"),
            rs.getString("telefono"),
            rs.getString("correo")
        );
    }
}
