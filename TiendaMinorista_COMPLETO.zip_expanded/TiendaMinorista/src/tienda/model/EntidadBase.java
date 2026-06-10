package tienda.model;

/**
 * Clase abstracta base para todas las entidades del sistema.
 * Unidad 3 - Clases Abstractas y Herencia
 */
public abstract class EntidadBase {
    protected String codigo;
    protected String nombre;
    protected boolean activo;

    public EntidadBase(String codigo, String nombre) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.activo = true;
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    // Método abstracto - cada entidad lo implementa diferente (Polimorfismo)
    public abstract String mostrarResumen();

    @Override
    public String toString() {
        return "[" + codigo + "] " + nombre + (activo ? "" : " (INACTIVO)");
    }
}
