package tienda.model;

/**
 * Proveedor hereda de Persona.
 * Unidad 3 - Herencia como mecanismo de reutilización
 */
public class Proveedor extends Persona implements IGestionable {
    private String nit;
    private String correo;

    public Proveedor(String codigo, String razonSocial, String nit,
                     String direccion, String telefono, String correo) {
        super(codigo, razonSocial, "NIT", nit, direccion, telefono);
        this.nit = nit;
        this.correo = correo;
    }

    @Override
    public String mostrarResumen() {
        return "Proveedor: " + nombre + " | NIT: " + nit + " | Tel: " + telefono;
    }

    @Override
    public void registrar() { System.out.println("Proveedor registrado: " + nombre); }
    @Override
    public void modificar() { System.out.println("Proveedor modificado: " + nombre); }
    @Override
    public void inactivar() { this.activo = false; }
    @Override
    public String obtenerInfo() { return mostrarResumen(); }

    public String getNit() { return nit; }
    public void setNit(String nit) { this.nit = nit; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
}
