package tienda.service;

import tienda.model.MovimientoContable;
import tienda.util.Conexion;
import tienda.util.LogUtil;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

/**
 * Servicio Contable. Registra movimientos bajo principio de partida doble.
 * Unidad 4 - Patrón Service
 */
public class ContabilidadService {

    public void registrarMovimientos(List<MovimientoContable> movimientos) {
        String sql = "INSERT OR IGNORE INTO movimientos_contables VALUES (?,?,?,?,?,?)";
        for (MovimientoContable m : movimientos) {
            try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
                ps.setString(1, m.getCodigoTransaccion());
                ps.setString(2, m.getFecha().toString());
                ps.setString(3, m.getTipoMovimiento());
                ps.setString(4, m.getCuentaContable());
                ps.setDouble(5, m.getValor());
                ps.setString(6, m.getDescripcion());
                ps.executeUpdate();
            } catch (SQLException e) {
                LogUtil.error("Error registrando movimiento contable: " + e.getMessage());
            }
        }
    }
}
