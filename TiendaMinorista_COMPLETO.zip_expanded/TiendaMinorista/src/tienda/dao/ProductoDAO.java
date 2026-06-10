package tienda.dao;

import tienda.model.Producto;
import tienda.util.Conexion;
import tienda.util.LogUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO de Producto. Maneja todas las operaciones SQL sobre la tabla productos.
 * Unidad 2 - Interacciones con base de datos (Tema 8)
 * Unidad 4 - Patrón DAO (Tema 13)
 */
public class ProductoDAO {

    public boolean insertar(Producto p) {
        String sql = "INSERT INTO productos VALUES (?,?,?,?,?,?,?,?,1)";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, p.getCodigo());
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getCategoria());
            ps.setDouble(4, p.getPrecioCompra());
            ps.setDouble(5, p.getPrecioVenta());
            ps.setInt(6, p.getStockActual());
            ps.setInt(7, p.getStockMinimo());
            ps.setInt(8, p.getStockMaximo());
            ps.executeUpdate();
            LogUtil.info("Producto insertado: " + p.getCodigo());
            return true;
        } catch (SQLException e) {
            LogUtil.error("Error insertando producto: " + e.getMessage());
            return false;
        }
    }

    public boolean actualizar(Producto p) {
        String sql = "UPDATE productos SET nombre=?, categoria=?, precio_compra=?, " +
                     "precio_venta=?, stock_actual=?, stock_minimo=?, stock_maximo=? " +
                     "WHERE codigo=?";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getCategoria());
            ps.setDouble(3, p.getPrecioCompra());
            ps.setDouble(4, p.getPrecioVenta());
            ps.setInt(5, p.getStockActual());
            ps.setInt(6, p.getStockMinimo());
            ps.setInt(7, p.getStockMaximo());
            ps.setString(8, p.getCodigo());
            ps.executeUpdate();
            LogUtil.info("Producto actualizado: " + p.getCodigo());
            return true;
        } catch (SQLException e) {
            LogUtil.error("Error actualizando producto: " + e.getMessage());
            return false;
        }
    }

    public boolean inactivar(String codigo) {
        String sql = "UPDATE productos SET activo=0 WHERE codigo=?";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.executeUpdate();
            LogUtil.info("Producto inactivado: " + codigo);
            return true;
        } catch (SQLException e) {
            LogUtil.error("Error inactivando producto: " + e.getMessage());
            return false;
        }
    }

    public Producto buscarPorCodigo(String codigo) {
        String sql = "SELECT * FROM productos WHERE codigo=?";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, codigo);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapear(rs);
        } catch (SQLException e) {
            LogUtil.error("Error buscando producto: " + e.getMessage());
        }
        return null;
    }

    public List<Producto> listarTodos() {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT * FROM productos WHERE activo=1 ORDER BY nombre";
        try (Statement st = Conexion.getConexion().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            LogUtil.error("Error listando productos: " + e.getMessage());
        }
        return lista;
    }

    public List<Producto> listarStockBajoMinimo() {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT * FROM productos WHERE activo=1 AND stock_actual < stock_minimo";
        try (Statement st = Conexion.getConexion().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            LogUtil.error("Error consultando stock mínimo: " + e.getMessage());
        }
        return lista;
    }

    public boolean actualizarStock(String codigo, int nuevoStock) {
        String sql = "UPDATE productos SET stock_actual=? WHERE codigo=?";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setInt(1, nuevoStock);
            ps.setString(2, codigo);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            LogUtil.error("Error actualizando stock: " + e.getMessage());
            return false;
        }
    }

    private Producto mapear(ResultSet rs) throws SQLException {
        Producto p = new Producto(
            rs.getString("codigo"),
            rs.getString("nombre"),
            rs.getString("categoria"),
            rs.getDouble("precio_compra"),
            rs.getDouble("precio_venta"),
            rs.getInt("stock_actual"),
            rs.getInt("stock_minimo"),
            rs.getInt("stock_maximo")
        );
        p.setActivo(rs.getInt("activo") == 1);
        return p;
    }
}
