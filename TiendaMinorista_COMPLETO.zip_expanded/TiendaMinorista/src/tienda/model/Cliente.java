package tienda.model;

/**
 * Cliente hereda de Persona.
 * Unidad 3 - Herencia, Polimorfismo
 */
public class Cliente extends Persona implements IGestionable {
    private String tipoCliente; // Minorista / Mayorista

    public Cliente(String codigo, String nombre, String tipoId, String numeroId,
                   String direccion, String telefono, String tipoCliente) {
        super(codigo, nombre, tipoId, numeroId, direccion, telefono);
        this.tipoCliente = tipoCliente;
    }

    @Override
    public String mostrarResumen() {
        return "Cliente: " + nombre + " | " + tipoIdentificacion + ": " +
               numeroIdentificacion + " | Tipo: " + tipoCliente;
    }

    @Override
    public void registrar() { System.out.println("Cliente registrado: " + nombre); }
    @Override
    public void modificar() { System.out.println("Cliente modificado: " + nombre); }
    @Override
    public void inactivar() { this.activo = false; }
    @Override
    public String obtenerInfo() { return mostrarResumen(); }

    public String getTipoCliente() { return tipoCliente; }
    public void setTipoCliente(String tipoCliente) { this.tipoCliente = tipoCliente; }
}
