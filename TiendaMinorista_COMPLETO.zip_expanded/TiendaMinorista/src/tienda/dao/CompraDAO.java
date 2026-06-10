package tienda.dao;

import tienda.model.Compra;
import tienda.model.ItemDocumento;
import tienda.util.Conexion;
import tienda.util.LogUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO de Compra.
 * Unidad 2 - Interacciones con base de datos (Tema 8)
 * Unidad 4 - Patrón DAO (Tema 13)
 */
public class CompraDAO {

    public boolean insertar(Compra c) {
        String sqlCompra = "INSERT INTO compras VALUES (?,?,?,?,?,?,0)";
        String sqlItem   = "INSERT INTO items_compra(numero_factura,codigo_producto,nombre_producto,cantidad,costo_unitario) VALUES (?,?,?,?,?)";
        Connection conn = Conexion.getConexion();
        try {
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sqlCompra)) {
                ps.setString(1, c.getNumeroFactura());
                ps.setString(2, c.getFechaFormateada());
                ps.setString(3, c.getCodigoProveedor());
                ps.setString(4, c.getNombreProveedor());
                ps.setDouble(5, c.getTotal());
                ps.setDouble(6, c.getIva());
                ps.executeUpdate();
            }

            for (ItemDocumento item : c.getItems()) {
                try (PreparedStatement ps = conn.prepareStatement(sqlItem)) {
                    ps.setString(1, c.getNumeroFactura());
                    ps.setString(2, item.getCodigoProducto());
                    ps.setString(3, item.getNombreProducto());
                    ps.setInt(4, item.getCantidad());
                    ps.setDouble(5, item.getPrecioUnitario());
                    ps.executeUpdate();
                }
            }

            conn.commit();
            conn.setAutoCommit(true);
            LogUtil.info("Compra registrada: " + c.getNumeroFactura());
            return true;
        } catch (SQLException e) {
            try { conn.rollback(); conn.setAutoCommit(true); } catch (SQLException ex) {}
            LogUtil.error("Error registrando compra: " + e.getMessage());
            return false;
        }
    }

    public List<Compra> listarTodas() {
        List<Compra> lista = new ArrayList<>();
        String sql = "SELECT * FROM compras WHERE anulado=0 ORDER BY fecha_hora DESC";
        try (Statement st = Conexion.getConexion().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            LogUtil.error("Error listando compras: " + e.getMessage());
        }
        return lista;
    }

    public List<Compra> listarPorProveedor(String codigoProveedor) {
        List<Compra> lista = new ArrayList<>();
        String sql = "SELECT * FROM compras WHERE codigo_proveedor=? AND anulado=0";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, codigoProveedor);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            LogUtil.error("Error consultando compras por proveedor: " + e.getMessage());
        }
        return lista;
    }

    private Compra mapear(ResultSet rs) throws SQLException {
        return new Compra(
            rs.getString("numero_factura"),
            rs.getString("codigo_proveedor"),
            rs.getString("nombre_proveedor")
        );
    }
}
