package tienda.ui;

import tienda.model.Cliente;
import tienda.service.ClienteService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Panel de gestión de Clientes.
 * Unidad 1 - GUI, Componentes, Eventos, Validaciones
 */
public class PanelClientes extends JPanel {

    private final ClienteService service = new ClienteService();
    private JTextField txtCodigo, txtNombre, txtNumId, txtDireccion, txtTelefono;
    private JComboBox<String> cmbTipoId, cmbTipoCliente;
    private JTable tabla;
    private DefaultTableModel modeloTabla;

    public PanelClientes() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel titulo = new JLabel("👤 Gestión de Clientes");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        add(titulo, BorderLayout.NORTH);
        add(crearFormulario(), BorderLayout.WEST);
        add(crearTabla(), BorderLayout.CENTER);
        cargarTabla();
    }

    private JPanel crearFormulario() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setPreferredSize(new Dimension(280, 0));
        panel.setBorder(BorderFactory.createTitledBorder("Datos del Cliente"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0;

        txtCodigo    = agregarCampo(panel, gbc, "Código *:");
        txtNombre    = agregarCampo(panel, gbc, "Nombre *:");

        // ComboBox tipo identificación
        gbc.gridx = 0; gbc.gridwidth = 1; gbc.weightx = 0;
        panel.add(new JLabel("Tipo ID *:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        cmbTipoId = new JComboBox<>(new String[]{"CC", "NIT", "CE", "PA"});
        panel.add(cmbTipoId, gbc);
        gbc.gridy++;

        txtNumId     = agregarCampo(panel, gbc, "Número ID *:");
        txtDireccion = agregarCampo(panel, gbc, "Dirección:");
        txtTelefono  = agregarCampo(panel, gbc, "Teléfono:");

        // ComboBox tipo cliente
        gbc.gridx = 0; gbc.gridwidth = 1; gbc.weightx = 0;
        panel.add(new JLabel("Tipo Cliente:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        cmbTipoCliente = new JComboBox<>(new String[]{"Minorista", "Mayorista"});
        panel.add(cmbTipoCliente, gbc);
        gbc.gridy++;

        JPanel botones = new JPanel(new GridLayout(1, 3, 5, 5));
        JButton btnGuardar   = new JButton("💾 Guardar");
        JButton btnInactivar = new JButton("🚫 Inactivar");
        JButton btnLimpiar   = new JButton("🔄 Limpiar");
        btnGuardar.addActionListener(e   -> guardarCliente());
        btnInactivar.addActionListener(e -> inactivarCliente());
        btnLimpiar.addActionListener(e   -> limpiarFormulario());
        botones.add(btnGuardar);
        botones.add(btnInactivar);
        botones.add(btnLimpiar);

        gbc.gridx = 0; gbc.gridwidth = 2;
        panel.add(botones, gbc);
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
        String[] cols = {"Código", "Nombre", "Tipo ID", "Número ID", "Tipo Cliente", "Teléfono"};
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
        for (Cliente c : service.listarTodos()) {
            modeloTabla.addRow(new Object[]{
                c.getCodigo(), c.getNombre(), c.getTipoIdentificacion(),
                c.getNumeroIdentificacion(), c.getTipoCliente(), c.getTelefono()
            });
        }
    }

    private void cargarEnFormulario() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) return;
        txtCodigo.setText((String) modeloTabla.getValueAt(fila, 0));
        txtNombre.setText((String) modeloTabla.getValueAt(fila, 1));
        cmbTipoId.setSelectedItem(modeloTabla.getValueAt(fila, 2));
        txtNumId.setText((String) modeloTabla.getValueAt(fila, 3));
        cmbTipoCliente.setSelectedItem(modeloTabla.getValueAt(fila, 4));
        txtTelefono.setText((String) modeloTabla.getValueAt(fila, 5));
    }

    private void guardarCliente() {
        try {
            String codigo = txtCodigo.getText().trim();
            String nombre = txtNombre.getText().trim();
            if (codigo.isEmpty() || nombre.isEmpty())
                throw new IllegalArgumentException("Código y nombre son obligatorios.");

            Cliente c = new Cliente(codigo, nombre,
                (String) cmbTipoId.getSelectedItem(),
                txtNumId.getText().trim(),
                txtDireccion.getText().trim(),
                txtTelefono.getText().trim(),
                (String) cmbTipoCliente.getSelectedItem());

            if (service.registrarCliente(c)) {
                JOptionPane.showMessageDialog(this, "Cliente guardado.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormulario();
                cargarTabla();
            } else {
                JOptionPane.showMessageDialog(this, "Error al guardar cliente.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void inactivarCliente() {
        String codigo = txtCodigo.getText().trim();
        if (codigo.isEmpty()) { JOptionPane.showMessageDialog(this, "Seleccione un cliente."); return; }
        service.inactivarCliente(codigo);
        limpiarFormulario();
        cargarTabla();
    }

    private void limpiarFormulario() {
        txtCodigo.setText(""); txtNombre.setText(""); txtNumId.setText("");
        txtDireccion.setText(""); txtTelefono.setText("");
        cmbTipoId.setSelectedIndex(0); cmbTipoCliente.setSelectedIndex(0);
        tabla.clearSelection();
    }
}
