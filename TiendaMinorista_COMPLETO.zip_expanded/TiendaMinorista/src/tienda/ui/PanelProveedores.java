package tienda.ui;

import tienda.model.Proveedor;
import tienda.service.ProveedorService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Panel de gestión de Proveedores (CRUD completo).
 * Unidad 1 - GUI, Componentes, Eventos, Validaciones (Temas 1-4)
 * Unidad 4 - Interacción front-end con back-end (Tema 14)
 */
public class PanelProveedores extends JPanel {

    private final ProveedorService service = new ProveedorService();

    private JTextField txtCodigo, txtNombre, txtNit, txtDireccion, txtTelefono, txtCorreo;
    private JTable tabla;
    private DefaultTableModel modeloTabla;

    public PanelProveedores() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titulo = new JLabel("🏭 Gestión de Proveedores");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        add(titulo, BorderLayout.NORTH);
        add(crearFormulario(), BorderLayout.WEST);
        add(crearTabla(), BorderLayout.CENTER);
        cargarTabla();
    }

    private JPanel crearFormulario() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setPreferredSize(new Dimension(290, 0));
        panel.setBorder(BorderFactory.createTitledBorder("Datos del Proveedor"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0;

        txtCodigo    = campo(panel, gbc, "Código *:");
        txtNombre    = campo(panel, gbc, "Razón Social *:");
        txtNit       = campo(panel, gbc, "NIT *:");
        txtDireccion = campo(panel, gbc, "Dirección:");
        txtTelefono  = campo(panel, gbc, "Teléfono:");
        txtCorreo    = campo(panel, gbc, "Correo:");

        JPanel botones = new JPanel(new GridLayout(1, 3, 5, 5));
        JButton btnGuardar   = new JButton("💾 Guardar");
        JButton btnModificar = new JButton("✏️ Modificar");
        JButton btnInactivar = new JButton("🚫 Inactivar");
        JButton btnLimpiar   = new JButton("🔄 Limpiar");

        btnGuardar.addActionListener(e   -> guardar());
        btnModificar.addActionListener(e -> modificar());
        btnInactivar.addActionListener(e -> inactivar());
        btnLimpiar.addActionListener(e   -> limpiar());

        JPanel bots2 = new JPanel(new GridLayout(2, 2, 5, 5));
        bots2.add(btnGuardar);
        bots2.add(btnModificar);
        bots2.add(btnInactivar);
        bots2.add(btnLimpiar);

        gbc.gridx = 0; gbc.gridwidth = 2;
        panel.add(bots2, gbc);
        return panel;
    }

    private JTextField campo(JPanel panel, GridBagConstraints gbc, String etiqueta) {
        gbc.gridx = 0; gbc.gridwidth = 1; gbc.weightx = 0;
        panel.add(new JLabel(etiqueta), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        JTextField txt = new JTextField(12);
        panel.add(txt, gbc);
        gbc.gridy++;
        return txt;
    }

    private JScrollPane crearTabla() {
        String[] cols = {"Código", "Razón Social", "NIT", "Dirección", "Teléfono", "Correo"};
        modeloTabla = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modeloTabla);
        tabla.setRowHeight(22);
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) cargarEnFormulario();
        });
        return new JScrollPane(tabla);
    }

    private void cargarTabla() {
        modeloTabla.setRowCount(0);
        for (Proveedor p : service.listarTodos()) {
            modeloTabla.addRow(new Object[]{
                p.getCodigo(), p.getNombre(), p.getNit(),
                p.getDireccion(), p.getTelefono(), p.getCorreo()
            });
        }
    }

    private void cargarEnFormulario() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) return;
        txtCodigo.setText((String) modeloTabla.getValueAt(fila, 0));
        txtNombre.setText((String) modeloTabla.getValueAt(fila, 1));
        txtNit.setText((String) modeloTabla.getValueAt(fila, 2));
        txtDireccion.setText((String) modeloTabla.getValueAt(fila, 3));
        txtTelefono.setText((String) modeloTabla.getValueAt(fila, 4));
        txtCorreo.setText((String) modeloTabla.getValueAt(fila, 5));
    }

    private Proveedor leerFormulario() {
        String codigo = txtCodigo.getText().trim();
        String nombre = txtNombre.getText().trim();
        String nit    = txtNit.getText().trim();
        if (codigo.isEmpty()) throw new IllegalArgumentException("El código es obligatorio.");
        if (nombre.isEmpty()) throw new IllegalArgumentException("La razón social es obligatoria.");
        if (nit.isEmpty())    throw new IllegalArgumentException("El NIT es obligatorio.");
        return new Proveedor(codigo, nombre, nit,
            txtDireccion.getText().trim(),
            txtTelefono.getText().trim(),
            txtCorreo.getText().trim());
    }

    private void guardar() {
        try {
            Proveedor p = leerFormulario();
            if (service.registrarProveedor(p)) {
                JOptionPane.showMessageDialog(this, "Proveedor guardado correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiar(); cargarTabla();
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo guardar. Verifique que el código no exista.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void modificar() {
        try {
            Proveedor p = leerFormulario();
            if (service.modificarProveedor(p)) {
                JOptionPane.showMessageDialog(this, "Proveedor actualizado.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                cargarTabla();
            } else {
                JOptionPane.showMessageDialog(this, "Proveedor no encontrado.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void inactivar() {
        String codigo = txtCodigo.getText().trim();
        if (codigo.isEmpty()) { JOptionPane.showMessageDialog(this, "Seleccione un proveedor."); return; }
        int confirm = JOptionPane.showConfirmDialog(this, "¿Inactivar proveedor " + codigo + "?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            service.inactivarProveedor(codigo);
            limpiar(); cargarTabla();
        }
    }

    private void limpiar() {
        txtCodigo.setText(""); txtNombre.setText(""); txtNit.setText("");
        txtDireccion.setText(""); txtTelefono.setText(""); txtCorreo.setText("");
        tabla.clearSelection();
    }
}
