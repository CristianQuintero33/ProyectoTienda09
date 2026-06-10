package tienda;

import tienda.ui.MainFrame;
import tienda.util.Conexion;
import tienda.util.LogUtil;

import javax.swing.*;

/**
 * Punto de entrada del sistema.
 * Inicializa la base de datos y lanza la interfaz gráfica.
 */
public class Main {
    public static void main(String[] args) {
        // Inicializar base de datos
        Conexion.getConexion();
        LogUtil.info("Sistema iniciado - Tienda Minorista");

        // Lanzar GUI en el hilo de eventos de Swing
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new MainFrame();
        });
    }
}
