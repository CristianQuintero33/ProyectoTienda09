package tienda.ui;

import tienda.model.Producto;
import tienda.service.ProductoService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Panel de gestión de Productos.
 * Unidad 1 - GUI, Componentes, Eventos, Validaciones (Temas 1-4)
 * Unidad 4 - Interacción front-end con back-end (Tema 14)
 */
public class PanelProductos extends JPanel {

    private final ProductoService service = new ProductoService();

    // Campos del formulario
    private JTextField txtCodigo, txtNombre, txtCategoria;
    private JTextField txtPrecioCompra, txtPrecioVenta;
    private JTextField txtStockActual, txtStockMinimo, txtStockMaximo;

    // Tabla
    private JTable tabla;
    private DefaultTableModel modeloTabla;

    public PanelProductos() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(crearTituloPanel("📦 Gestión de Productos"), BorderLayout.NORTH);
        add(crearFormulario(), BorderLayout.WEST);
        add(crearTabla(), BorderLayout.CENTER);
        cargarTabla();
    }

    private JLabel crearTituloPanel(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 18));
        lbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        return lbl;
    }

    private JPanel crearFormulario() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setPreferredSize(new Dimension(280, 0));
        panel.setBorder(BorderFactory.createTitledBorder("Datos del Producto"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0;

        txtCodigo       = agregarCampo(panel, gbc, "Código *:");
        txtNombre       = agregarCampo(panel, gbc, "Nombre *:");
        txtCategoria    = agregarCampo(panel, gbc, "Categoría:");
        txtPrecioCompra = agregarCampo(panel, gbc, "Precio Compra *:");
        txtPrecioVenta  = agregarCampo(panel, gbc, "Precio Venta *:");
        txtStockActual  = agregarCampo(panel, gbc, "Stock Actual:");
        txtStockMinimo  = agregarCampo(panel, gbc, "Stock Mínimo:");
        txtStockMaximo  = agregarCampo(panel, gbc, "Stock Máximo:");

        // Botones
        JPanel botones = new JPanel(new GridLayout(2, 2, 5, 5));
        JButton btnGuardar   = new JButton("💾 Guardar");
        JButton btnModificar = new JButton("✏️ Modificar");
        JButton btnInactivar = new JButton("🚫 Inactivar");
        JButton btnLimpiar   = new JButton("🔄 Limpiar");
        JButton btnStockBajo = new JButton("⚠️ Stock Bajo");

        btnGuardar.addActionListener(e   -> guardarProducto());
        btnModificar.addActionListener(e -> modificarProducto());
        btnInactivar.addActionListener(e -> inactivarProducto());
        btnLimpiar.addActionListener(e   -> limpiarFormulario());
        btnStockBajo.addActionListener(e -> mostrarStockBajo());

        botones.add(btnGuardar);
        botones.add(btnModificar);
        botones.add(btnInactivar);
        botones.add(btnLimpiar);

        gbc.gridx = 0; gbc.gridwidth = 2;
        panel.add(botones, gbc);
        gbc.gridy++;
        panel.add(btnStockBajo, gbc);

        return panel;
    }

    private JTextField agregarCampo(JPanel panel, GridBagConstraints gbc, String etiqueta) {
        gbc.gridx = 0; gbc.gridwidth = 1; gbc.weightx = 0;
        panel.add(new JLabel(etiqueta), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        JTextField txt = new JTextField(12);
        panel.add(txt, gbc);
        gbc.gridy++;
        return txt;
    }

    private JScrollPane crearTabla() {
        String[] columnas = {"Código", "Nombre", "Categoría", "P.Compra", "P.Venta", "Stock", "Mínimo"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modeloTabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) cargarEnFormulario();
        });
        tabla.setRowHeight(22);
        return new JScrollPane(tabla);
    }

    private void cargarTabla() {
        modeloTabla.setRowCount(0);
        List<Producto> lista = service.listarTodos();
        for (Producto p : lista) {
            modeloTabla.addRow(new Object[]{
                p.getCodigo(), p.getNombre(), p.getCategoria(),
                String.format("%.0f", p.getPrecioCompra()),
                String.format("%.0f", p.getPrecioVenta()),
                p.getStockActual(), p.getStockMinimo()
            });
        }
    }

    private void cargarEnFormulario() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) return;
        txtCodigo.setText((String) modeloTabla.getValueAt(fila, 0));
        txtNombre.setText((String) modeloTabla.getValueAt(fila, 1));
        txtCategoria.setText((String) modeloTabla.getValueAt(fila, 2));
        txtPrecioCompra.setText((String) modeloTabla.getValueAt(fila, 3));
        txtPrecioVenta.setText((String) modeloTabla.getValueAt(fila, 4));
        txtStockActual.setText(String.valueOf(modeloTabla.getValueAt(fila, 5)));
        txtStockMinimo.setText(String.valueOf(modeloTabla.getValueAt(fila, 6)));
    }

    private void guardarProducto() {
        try {
            Producto p = leerFormulario();
            if (service.registrarProducto(p)) {
                JOptionPane.showMessageDialog(this, "Producto guardado correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormulario();
                cargarTabla();
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo guardar. Verifique que el código no exista.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void modificarProducto() {
        try {
            Producto p = leerFormulario();
            if (service.modificarProducto(p)) {
                JOptionPane.showMessageDialog(this, "Producto modificado.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                cargarTabla();
            } else {
                JOptionPane.showMessageDialog(this, "Producto no encontrado.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void inactivarProducto() {
        String codigo = txtCodigo.getText().trim();
        if (codigo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Seleccione un producto.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "¿Inactivar producto " + codigo + "?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            service.inactivarProducto(codigo);
            limpiarFormulario();
            cargarTabla();
        }
    }

    private void mostrarStockBajo() {
        List<Producto> bajos = service.productosStockBajo();
        if (bajos.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Todos los productos tienen stock suficiente.", "Stock OK", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        StringBuilder sb = new StringBuilder("Productos con stock bajo mínimo:\n\n");
        for (Producto p : bajos) {
            sb.append("• ").append(p.getNombre())
              .append(" | Stock: ").append(p.getStockActual())
              .append(" | Mínimo: ").append(p.getStockMinimo()).append("\n");
        }
        JOptionPane.showMessageDialog(this, sb.toString(), "⚠️ Stock Bajo", JOptionPane.WARNING_MESSAGE);
    }

    private Producto leerFormulario() {
        // Validaciones - Unidad 1 Tema 4
        String codigo = txtCodigo.getText().trim();
        String nombre = txtNombre.getText().trim();
        if (codigo.isEmpty()) throw new IllegalArgumentException("El código es obligatorio.");
        if (nombre.isEmpty()) throw new IllegalArgumentException("El nombre es obligatorio.");

        double precioCompra, precioVenta;
        int stockActual, stockMinimo, stockMaximo;
        try {
            precioCompra = Double.parseDouble(txtPrecioCompra.getText().trim());
            precioVenta  = Double.parseDouble(txtPrecioVenta.getText().trim());
            stockActual  = Integer.parseInt(txtStockActual.getText().trim().isEmpty() ? "0" : txtStockActual.getText().trim());
            stockMinimo  = Integer.parseInt(txtStockMinimo.getText().trim().isEmpty() ? "0" : txtStockMinimo.getText().trim());
            stockMaximo  = Integer.parseInt(txtStockMaximo.getText().trim().isEmpty() ? "100" : txtStockMaximo.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Precios y stocks deben ser números válidos.");
        }

        if (precioVenta <= 0) throw new IllegalArgumentException("El precio de venta debe ser mayor a 0.");

        return new Producto(codigo, nombre, txtCategoria.getText().trim(),
                            precioCompra, precioVenta, stockActual, stockMinimo, stockMaximo);
    }

    private void limpiarFormulario() {
        txtCodigo.setText(""); txtNombre.setText(""); txtCategoria.setText("");
        txtPrecioCompra.setText(""); txtPrecioVenta.setText("");
        txtStockActual.setText(""); txtStockMinimo.setText(""); txtStockMaximo.setText("");
        tabla.clearSelection();
    }
}
