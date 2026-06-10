package tienda.dao;

import tienda.model.ItemDocumento;
import tienda.model.Venta;
import tienda.util.Conexion;
import tienda.util.LogUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO de Venta.
 * Unidad 2 - Interacciones con base de datos
 */
public class VentaDAO {

    public boolean insertar(Venta v) {
        String sqlVenta = "INSERT INTO ventas VALUES (?,?,?,?,?,?,?,0)";
        String sqlItem  = "INSERT INTO items_venta(numero_factura,codigo_producto,nombre_producto,cantidad,precio_unitario) VALUES (?,?,?,?,?)";
        Connection conn = Conexion.getConexion();
        try {
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sqlVenta)) {
                ps.setString(1, v.getNumeroFactura());
                ps.setString(2, v.getFechaFormateada());
                ps.setString(3, v.getCodigoCliente());
                ps.setString(4, v.getNombreCliente());
                ps.setString(5, v.getFormaPago());
                ps.setDouble(6, v.getTotal());
                ps.setDouble(7, v.getIva());
                ps.executeUpdate();
            }

            for (ItemDocumento item : v.getItems()) {
                try (PreparedStatement ps = conn.prepareStatement(sqlItem)) {
                    ps.setString(1, v.getNumeroFactura());
                    ps.setString(2, item.getCodigoProducto());
                    ps.setString(3, item.getNombreProducto());
                    ps.setInt(4, item.getCantidad());
                    ps.setDouble(5, item.getPrecioUnitario());
                    ps.executeUpdate();
                }
            }

            conn.commit();
            conn.setAutoCommit(true);
            LogUtil.info("Venta registrada: " + v.getNumeroFactura());
            return true;
        } catch (SQLException e) {
            try { conn.rollback(); conn.setAutoCommit(true); } catch (SQLException ex) {}
            LogUtil.error("Error registrando venta: " + e.getMessage());
            return false;
        }
    }

    public boolean anular(String numeroFactura) {
        String sql = "UPDATE ventas SET anulado=1 WHERE numero_factura=?";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, numeroFactura);
            ps.executeUpdate();
            LogUtil.advertencia("Venta anulada: " + numeroFactura);
            return true;
        } catch (SQLException e) {
            LogUtil.error("Error anulando venta: " + e.getMessage());
            return false;
        }
    }

    public List<Venta> listarPorFecha(String fecha) {
        List<Venta> lista = new ArrayList<>();
        String sql = "SELECT * FROM ventas WHERE fecha_hora LIKE ? AND anulado=0";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, fecha + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            LogUtil.error("Error consultando ventas: " + e.getMessage());
        }
        return lista;
    }

    public List<Venta> listarPorCliente(String codigoCliente) {
        List<Venta> lista = new ArrayList<>();
        String sql = "SELECT * FROM ventas WHERE codigo_cliente=? AND anulado=0";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, codigoCliente);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            LogUtil.error("Error consultando historial cliente: " + e.getMessage());
        }
        return lista;
    }

    public List<Venta> listarTodas() {
        List<Venta> lista = new ArrayList<>();
        String sql = "SELECT * FROM ventas WHERE anulado=0 ORDER BY fecha_hora DESC";
        try (Statement st = Conexion.getConexion().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            LogUtil.error("Error listando ventas: " + e.getMessage());
        }
        return lista;
    }

    private Venta mapear(ResultSet rs) throws SQLException {
        return new Venta(
            rs.getString("numero_factura"),
            rs.getString("codigo_cliente"),
            rs.getString("nombre_cliente"),
            rs.getString("forma_pago")
        );
    }
}
