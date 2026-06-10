package tienda.model;

/**
 * Interfaz que deben implementar todas las entidades gestionables.
 * Unidad 3 - Interfaces
 */
public interface IGestionable {
    void registrar();
    void modificar();
    void inactivar();
    String obtenerInfo();
}
