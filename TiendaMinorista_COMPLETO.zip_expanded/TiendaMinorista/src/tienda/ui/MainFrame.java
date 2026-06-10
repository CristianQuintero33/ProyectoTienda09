package tienda.ui;

import tienda.util.Conexion;
import tienda.util.LogUtil;

import javax.swing.*;
import java.awt.*;

/**
 * Ventana principal del sistema.
 * Unidad 1 - Diseño de interfaces gráficas, Componentes GUI, Eventos (Temas 1-3)
 */
public class MainFrame extends JFrame {

    private JPanel panelContenido;
    private CardLayout cardLayout;

    private PanelProductos    panelProductos;
    private PanelClientes     panelClientes;
    private PanelProveedores  panelProveedores;
    private PanelVentas       panelVentas;
    private PanelCompras      panelCompras;
    private PanelReportes     panelReportes;

    public MainFrame() {
        super("Sistema de Gestión - Tienda Minorista");
        LogUtil.info("Iniciando aplicación");
        initUI();
    }

    private void initUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 680);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ── Panel de navegación lateral ──────────────────────────────
        JPanel panelNav = new JPanel();
        panelNav.setLayout(new BoxLayout(panelNav, BoxLayout.Y_AXIS));
        panelNav.setBackground(new Color(33, 37, 41));
        panelNav.setPreferredSize(new Dimension(175, 0));
        panelNav.setBorder(BorderFactory.createEmptyBorder(20, 10, 10, 10));

        JLabel titulo = new JLabel("<html><center>🏪 Tienda<br>Minorista</center></html>");
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 14));
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        titulo.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        panelNav.add(titulo);

        String[] modulos = {"📦 Productos", "👤 Clientes", "🏭 Proveedores", "🧾 Ventas", "📥 Compras", "📊 Reportes"};
        String[] cards   = {"PRODUCTOS",    "CLIENTES",    "PROVEEDORES",    "VENTAS",    "COMPRAS",    "REPORTES"};

        for (int i = 0; i < modulos.length; i++) {
            final String card = cards[i];
            JButton btn = crearBotonNav(modulos[i]);
            btn.addActionListener(e -> mostrarPanel(card));
            panelNav.add(btn);
            panelNav.add(Box.createVerticalStrut(8));
        }

        panelNav.add(Box.createVerticalGlue());

        JButton btnSalir = crearBotonNav("🚪 Salir");
        btnSalir.setBackground(new Color(220, 53, 69));
        btnSalir.addActionListener(e -> {
            Conexion.cerrar();
            LogUtil.info("Aplicación cerrada");
            System.exit(0);
        });
        panelNav.add(btnSalir);

        // ── Panel de contenido con CardLayout ────────────────────────
        cardLayout = new CardLayout();
        panelContenido = new JPanel(cardLayout);

        panelProductos   = new PanelProductos();
        panelClientes    = new PanelClientes();
        panelProveedores = new PanelProveedores();
        panelVentas      = new PanelVentas();
        panelCompras     = new PanelCompras();
        panelReportes    = new PanelReportes();

        panelContenido.add(panelProductos,   "PRODUCTOS");
        panelContenido.add(panelClientes,    "CLIENTES");
        panelContenido.add(panelProveedores, "PROVEEDORES");
        panelContenido.add(panelVentas,      "VENTAS");
        panelContenido.add(panelCompras,     "COMPRAS");
        panelContenido.add(panelReportes,    "REPORTES");

        add(panelNav,       BorderLayout.WEST);
        add(panelContenido, BorderLayout.CENTER);

        mostrarPanel("PRODUCTOS");
        setVisible(true);
    }

    private void mostrarPanel(String nombre) {
        cardLayout.show(panelContenido, nombre);
        LogUtil.info("Navegando a: " + nombre);
    }

    private JButton crearBotonNav(String texto) {
        JButton btn = new JButton(texto);
        btn.setMaximumSize(new Dimension(155, 38));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setBackground(new Color(52, 58, 64));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }
}
