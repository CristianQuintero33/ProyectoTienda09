package tienda.model;

/**
 * Clase abstracta Persona. Base para Cliente y Proveedor.
 * Unidad 3 - Herencia como mecanismo de reutilización
 */
public abstract class Persona extends EntidadBase {
    protected String tipoIdentificacion;
    protected String numeroIdentificacion;
    protected String direccion;
    protected String telefono;

    public Persona(String codigo, String nombre, String tipoId, String numeroId,
                   String direccion, String telefono) {
        super(codigo, nombre);
        this.tipoIdentificacion = tipoId;
        this.numeroIdentificacion = numeroId;
        this.direccion = direccion;
        this.telefono = telefono;
    }

    public String getTipoIdentificacion() { return tipoIdentificacion; }
    public void setTipoIdentificacion(String t) { this.tipoIdentificacion = t; }
    public String getNumeroIdentificacion() { return numeroIdentificacion; }
    public void setNumeroIdentificacion(String n) { this.numeroIdentificacion = n; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String d) { this.direccion = d; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String t) { this.telefono = t; }
}
