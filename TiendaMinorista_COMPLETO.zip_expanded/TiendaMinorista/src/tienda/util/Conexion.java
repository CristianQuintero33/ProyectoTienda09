package tienda.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Clase de conexión a base de datos SQLite.
 * Unidad 2 - Conexión a base de datos
 * SQLite no requiere servidor externo: el archivo .db se crea en el proyecto.
 */
public class Conexion {
    private static final String URL = "jdbc:sqlite:tienda.db";
    private static Connection instancia = null;

    private Conexion() {}

    public static Connection getConexion() {
        try {
            if (instancia == null || instancia.isClosed()) {
                Class.forName("org.sqlite.JDBC");
                instancia = DriverManager.getConnection(URL);
                instancia.setAutoCommit(true);
                crearTablas(instancia);
            }
        } catch (Exception e) {
            System.err.println("Error de conexión: " + e.getMessage());
        }
        return instancia;
    }

    private static void crearTablas(Connection conn) throws SQLException {
        Statement st = conn.createStatement();

        st.execute("""
            CREATE TABLE IF NOT EXISTS productos (
                codigo TEXT PRIMARY KEY,
                nombre TEXT NOT NULL,
                categoria TEXT,
                precio_compra REAL,
                precio_venta REAL,
                stock_actual INTEGER,
                stock_minimo INTEGER,
                stock_maximo INTEGER,
                activo INTEGER DEFAULT 1
            )
        """);

        st.execute("""
            CREATE TABLE IF NOT EXISTS clientes (
                codigo TEXT PRIMARY KEY,
                nombre TEXT NOT NULL,
                tipo_identificacion TEXT,
                numero_identificacion TEXT,
                direccion TEXT,
                telefono TEXT,
                tipo_cliente TEXT,
                activo INTEGER DEFAULT 1
            )
        """);

        st.execute("""
            CREATE TABLE IF NOT EXISTS proveedores (
                codigo TEXT PRIMARY KEY,
                nombre TEXT NOT NULL,
                nit TEXT,
                direccion TEXT,
                telefono TEXT,
                correo TEXT,
                activo INTEGER DEFAULT 1
            )
        """);

        st.execute("""
            CREATE TABLE IF NOT EXISTS ventas (
                numero_factura TEXT PRIMARY KEY,
                fecha_hora TEXT,
                codigo_cliente TEXT,
                nombre_cliente TEXT,
                forma_pago TEXT,
                total REAL,
                iva REAL,
                anulado INTEGER DEFAULT 0
            )
        """);

        st.execute("""
            CREATE TABLE IF NOT EXISTS items_venta (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                numero_factura TEXT,
                codigo_producto TEXT,
                nombre_producto TEXT,
                cantidad INTEGER,
                precio_unitario REAL
            )
        """);

        st.execute("""
            CREATE TABLE IF NOT EXISTS compras (
                numero_factura TEXT PRIMARY KEY,
                fecha_hora TEXT,
                codigo_proveedor TEXT,
                nombre_proveedor TEXT,
                total REAL,
                iva REAL,
                anulado INTEGER DEFAULT 0
            )
        """);

        st.execute("""
            CREATE TABLE IF NOT EXISTS items_compra (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                numero_factura TEXT,
                codigo_producto TEXT,
                nombre_producto TEXT,
                cantidad INTEGER,
                costo_unitario REAL
            )
        """);

        st.execute("""
            CREATE TABLE IF NOT EXISTS movimientos_contables (
                codigo TEXT PRIMARY KEY,
                fecha TEXT,
                tipo_movimiento TEXT,
                cuenta_contable TEXT,
                valor REAL,
                descripcion TEXT
            )
        """);

        st.close();
        System.out.println("Tablas verificadas/creadas correctamente.");
    }

    public static void cerrar() {
        try {
            if (instancia != null && !instancia.isClosed()) {
                instancia.close();
            }
        } catch (SQLException e) {
            System.err.println("Error al cerrar conexión: " + e.getMessage());
        }
    }
}
