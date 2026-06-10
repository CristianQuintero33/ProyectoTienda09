package tienda.ui;

import tienda.model.ItemDocumento;
import tienda.model.Producto;
import tienda.model.Venta;
import tienda.service.ClienteService;
import tienda.service.ProductoService;
import tienda.service.VentaService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Panel de registro y consulta de Ventas.
 * Unidad 1 - GUI, Eventos, Validaciones
 * Unidad 4 - Interacción front-end con back-end
 */
public class PanelVentas extends JPanel {

    private final VentaService ventaService     = new VentaService();
    private final ProductoService productoSvc   = new ProductoService();
    private final ClienteService clienteSvc     = new ClienteService();

    // Campos nueva venta
    private JComboBox<String> cmbCliente, cmbFormaPago, cmbProducto;
    private JTextField txtCantidad;
    private JLabel lblTotal;

    // Tabla de ítems en curso
    private DefaultTableModel modeloItems;
    private Venta ventaEnCurso;

    // Tabla historial
    private DefaultTableModel modeloHistorial;

    public PanelVentas() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel titulo = new JLabel("🧾 Registro de Ventas");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        add(titulo, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
            crearPanelNuevaVenta(), crearPanelHistorial());
        split.setDividerLocation(320);
        add(split, BorderLayout.CENTER);

        nuevaVenta();
        cargarHistorial();
    }

    private JPanel crearPanelNuevaVenta() {
        JPanel panel = new JPanel(new BorderLayout(10, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Nueva Venta"));

        // Fila superior: cliente + forma de pago
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        top.add(new JLabel("Cliente:"));
        cmbCliente = new JComboBox<>();
        cargarClientes();
        cmbCliente.setPreferredSize(new Dimension(200, 28));
        top.add(cmbCliente);
        top.add(new JLabel("Forma de Pago:"));
        cmbFormaPago = new JComboBox<>(new String[]{"Efectivo", "Tarjeta", "Transferencia", "Crédito"});
        top.add(cmbFormaPago);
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
        JButton btnAgregar = new JButton("➕ Agregar");
        btnAgregar.addActionListener(e -> agregarItem());
        addItem.add(btnAgregar);
        centro.add(addItem, BorderLayout.NORTH);

        modeloItems = new DefaultTableModel(new String[]{"Producto", "Cantidad", "P.Unitario", "Subtotal"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tablaItems = new JTable(modeloItems);
        tablaItems.setRowHeight(22);
        centro.add(new JScrollPane(tablaItems), BorderLayout.CENTER);

        panel.add(centro, BorderLayout.CENTER);

        // Fila inferior: total + botones
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        lblTotal = new JLabel("Total: $0");
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 14));
        bottom.add(lblTotal);
        JButton btnRegistrar = new JButton("✅ Registrar Venta");
        btnRegistrar.setBackground(new Color(40, 167, 69));
        btnRegistrar.setForeground(Color.WHITE);
        btnRegistrar.addActionListener(e -> registrarVenta());
        JButton btnNueva = new JButton("🔄 Nueva");
        btnNueva.addActionListener(e -> nuevaVenta());
        bottom.add(btnNueva);
        bottom.add(btnRegistrar);
        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel crearPanelHistorial() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Historial de Ventas"));
        String[] cols = {"Factura", "Fecha", "Cliente", "Forma Pago", "Total", "IVA"};
        modeloHistorial = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tablaHistorial = new JTable(modeloHistorial);
        tablaHistorial.setRowHeight(22);
        panel.add(new JScrollPane(tablaHistorial), BorderLayout.CENTER);

        JButton btnAnular = new JButton("🚫 Anular Venta Seleccionada");
        btnAnular.addActionListener(e -> {
            int fila = tablaHistorial.getSelectedRow();
            if (fila < 0) { JOptionPane.showMessageDialog(this, "Seleccione una venta."); return; }
            String nro = (String) modeloHistorial.getValueAt(fila, 0);
            ventaService.anularVenta(nro);
            cargarHistorial();
        });
        panel.add(btnAnular, BorderLayout.SOUTH);
        return panel;
    }

    private void cargarClientes() {
        cmbCliente.removeAllItems();
        clienteSvc.listarTodos().forEach(c -> cmbCliente.addItem(c.getCodigo() + " - " + c.getNombre()));
    }

    private void cargarProductos() {
        cmbProducto.removeAllItems();
        productoSvc.listarTodos().forEach(p ->
            cmbProducto.addItem(p.getCodigo() + " - " + p.getNombre() + " ($" + (int)p.getPrecioVenta() + ")"));
    }

    private void nuevaVenta() {
        ventaEnCurso = null;
        modeloItems.setRowCount(0);
        lblTotal.setText("Total: $0");
        cargarClientes();
        cargarProductos();
    }

    private void agregarItem() {
        try {
            String selProd = (String) cmbProducto.getSelectedItem();
            if (selProd == null) return;
            String codProd = selProd.split(" - ")[0];
            Producto p = productoSvc.buscar(codProd);
            if (p == null) { JOptionPane.showMessageDialog(this, "Producto no encontrado."); return; }

            int cantidad = Integer.parseInt(txtCantidad.getText().trim());
            if (cantidad <= 0) throw new NumberFormatException();
            if (cantidad > p.getStockActual()) {
                JOptionPane.showMessageDialog(this, "Stock insuficiente. Disponible: " + p.getStockActual());
                return;
            }

            // Inicializar venta si es la primera línea
            if (ventaEnCurso == null) {
                String selCliente = (String) cmbCliente.getSelectedItem();
                if (selCliente == null) { JOptionPane.showMessageDialog(this, "Seleccione un cliente."); return; }
                String codCli = selCliente.split(" - ")[0];
                String nomCli = selCliente.split(" - ")[1];
                ventaEnCurso = new Venta(ventaService.generarNumeroFactura(), codCli, nomCli,
                    (String) cmbFormaPago.getSelectedItem());
            }

            ItemDocumento item = new ItemDocumento(p.getCodigo(), p.getNombre(), cantidad, p.getPrecioVenta());
            ventaEnCurso.agregarItem(item);
            modeloItems.addRow(new Object[]{
                p.getNombre(), cantidad,
                String.format("$%.0f", p.getPrecioVenta()),
                String.format("$%.0f", item.getSubtotal())
            });
            lblTotal.setText(String.format("Total: $%.0f  (+IVA: $%.0f)", ventaEnCurso.getTotal(), ventaEnCurso.getIva()));

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Ingrese una cantidad válida.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void registrarVenta() {
        if (ventaEnCurso == null || ventaEnCurso.getItems().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Agregue al menos un producto.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (ventaService.registrarVenta(ventaEnCurso)) {
            JOptionPane.showMessageDialog(this,
                "✅ Venta registrada: " + ventaEnCurso.getNumeroFactura() +
                "\nTotal: $" + String.format("%.0f", ventaEnCurso.getTotal()),
                "Éxito", JOptionPane.INFORMATION_MESSAGE);
            nuevaVenta();
            cargarHistorial();
        } else {
            JOptionPane.showMessageDialog(this, "Error al registrar la venta.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarHistorial() {
        modeloHistorial.setRowCount(0);
        List<Venta> ventas = ventaService.listarTodas();
        for (Venta v : ventas) {
            modeloHistorial.addRow(new Object[]{
                v.getNumeroFactura(), v.getFechaFormateada(),
                v.getNombreCliente(), v.getFormaPago(),
                String.format("$%.0f", v.getTotal()),
                String.format("$%.0f", v.getIva())
            });
        }
    }
}
