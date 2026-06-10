package tienda.ui;

import tienda.model.Compra;
import tienda.model.ItemDocumento;
import tienda.model.Producto;
import tienda.service.CompraService;
import tienda.service.ProductoService;
import tienda.service.ProveedorService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Panel de registro de Compras a proveedores.
 * Unidad 1 - GUI, Eventos, Validaciones (Temas 1-4)
 * Unidad 4 - Interacción front-end con back-end (Tema 14)
 */
public class PanelCompras extends JPanel {

    private final CompraService compraService       = new CompraService();
    private final ProductoService productoService   = new ProductoService();
    private final ProveedorService proveedorService = new ProveedorService();

    private JComboBox<String> cmbProveedor, cmbProducto;
    private JTextField txtCantidad, txtCostoUnitario;
    private JLabel lblTotal;

    private DefaultTableModel modeloItems;
    private Compra compraEnCurso;

    private DefaultTableModel modeloHistorial;

    public PanelCompras() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titulo = new JLabel("📥 Registro de Compras");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        add(titulo, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
            crearPanelNuevaCompra(), crearPanelHistorial());
        split.setDividerLocation(320);
        add(split, BorderLayout.CENTER);

        nuevaCompra();
        cargarHistorial();
    }

    private JPanel crearPanelNuevaCompra() {
        JPanel panel = new JPanel(new BorderLayout(10, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Nueva Compra a Proveedor"));

        // Fila superior: proveedor
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        top.add(new JLabel("Proveedor:"));
        cmbProveedor = new JComboBox<>();
        cargarProveedores();
        cmbProveedor.setPreferredSize(new Dimension(250, 28));
        top.add(cmbProveedor);
        panel.add(top, BorderLayout.NORTH);

        // Centro: agregar productos
        JPanel centro = new JPanel(new BorderLayout(5, 5));

        JPanel addItem = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        addItem.add(new JLabel("Producto:"));
        cmbProducto = new JComboBox<>();
        cargarProductos();
        cmbProducto.setPreferredSize(new Dimension(200, 28));
        addItem.add(cmbProducto);
        addItem.add(new JLabel("Cantidad:"));
        txtCantidad = new JTextField("1", 5);
        addItem.add(txtCantidad);
        addItem.add(new JLabel("Costo unitario:"));
        txtCostoUnitario = new JTextField("0", 8);
        addItem.add(txtCostoUnitario);
        JButton btnAgregar = new JButton("➕ Agregar");
        btnAgregar.addActionListener(e -> agregarItem());
        addItem.add(btnAgregar);
        centro.add(addItem, BorderLayout.NORTH);

        modeloItems = new DefaultTableModel(new String[]{"Producto", "Cantidad", "Costo Unit.", "Subtotal"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tablaItems = new JTable(modeloItems);
        tablaItems.setRowHeight(22);
        centro.add(new JScrollPane(tablaItems), BorderLayout.CENTER);
        panel.add(centro, BorderLayout.CENTER);

        // Fila inferior
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        lblTotal = new JLabel("Total: $0");
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 14));
        bottom.add(lblTotal);
        JButton btnRegistrar = new JButton("✅ Registrar Compra");
        btnRegistrar.setBackground(new Color(0, 123, 255));
        btnRegistrar.setForeground(Color.WHITE);
        btnRegistrar.addActionListener(e -> registrarCompra());
        JButton btnNueva = new JButton("🔄 Nueva");
        btnNueva.addActionListener(e -> nuevaCompra());
        bottom.add(btnNueva);
        bottom.add(btnRegistrar);
        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel crearPanelHistorial() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Historial de Compras"));
        String[] cols = {"Factura", "Fecha", "Proveedor", "Total", "IVA"};
        modeloHistorial = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tablaHistorial = new JTable(modeloHistorial);
        tablaHistorial.setRowHeight(22);
        panel.add(new JScrollPane(tablaHistorial), BorderLayout.CENTER);
        return panel;
    }

    private void cargarProveedores() {
        cmbProveedor.removeAllItems();
        proveedorService.listarTodos().forEach(p ->
            cmbProveedor.addItem(p.getCodigo() + " - " + p.getNombre()));
    }

    private void cargarProductos() {
        cmbProducto.removeAllItems();
        productoService.listarTodos().forEach(p ->
            cmbProducto.addItem(p.getCodigo() + " - " + p.getNombre()));
    }

    private void nuevaCompra() {
        compraEnCurso = null;
        modeloItems.setRowCount(0);
        lblTotal.setText("Total: $0");
        cargarProveedores();
        cargarProductos();
    }

    private void agregarItem() {
        try {
            String selProd = (String) cmbProducto.getSelectedItem();
            if (selProd == null) return;
            String codProd = selProd.split(" - ")[0];
            Producto p = productoService.buscar(codProd);
            if (p == null) { JOptionPane.showMessageDialog(this, "Producto no encontrado."); return; }

            int cantidad = Integer.parseInt(txtCantidad.getText().trim());
            double costo = Double.parseDouble(txtCostoUnitario.getText().trim());
            if (cantidad <= 0 || costo <= 0) throw new NumberFormatException();

            // Inicializar compra si es la primera línea
            if (compraEnCurso == null) {
                String selProv = (String) cmbProveedor.getSelectedItem();
                if (selProv == null) { JOptionPane.showMessageDialog(this, "Seleccione un proveedor."); return; }
                String codProv = selProv.split(" - ")[0];
                String nomProv = selProv.split(" - ")[1];
                compraEnCurso = new Compra(compraService.generarNumeroFactura(), codProv, nomProv);
            }

            ItemDocumento item = new ItemDocumento(p.getCodigo(), p.getNombre(), cantidad, costo);
            compraEnCurso.agregarItem(item);
            modeloItems.addRow(new Object[]{
                p.getNombre(), cantidad,
                String.format("$%.0f", costo),
                String.format("$%.0f", item.getSubtotal())
            });
            lblTotal.setText(String.format("Total: $%.0f  (+IVA: $%.0f)",
                compraEnCurso.getTotal(), compraEnCurso.getIva()));

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Ingrese cantidad y costo válidos.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void registrarCompra() {
        if (compraEnCurso == null || compraEnCurso.getItems().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Agregue al menos un producto.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (compraService.registrarCompra(compraEnCurso)) {
            JOptionPane.showMessageDialog(this,
                "✅ Compra registrada: " + compraEnCurso.getNumeroFactura() +
                "\nTotal: $" + String.format("%.0f", compraEnCurso.getTotal()),
                "Éxito", JOptionPane.INFORMATION_MESSAGE);
            nuevaCompra();
            cargarHistorial();
        } else {
            JOptionPane.showMessageDialog(this, "Error al registrar la compra.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarHistorial() {
        modeloHistorial.setRowCount(0);
        for (Compra c : compraService.listarTodas()) {
            modeloHistorial.addRow(new Object[]{
                c.getNumeroFactura(), c.getFechaFormateada(),
                c.getNombreProveedor(),
                String.format("$%.0f", c.getTotal()),
                String.format("$%.0f", c.getIva())
            });
        }
    }
}
