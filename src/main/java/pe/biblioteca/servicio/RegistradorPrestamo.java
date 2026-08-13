package pe.biblioteca.servicio;

/**
 * Responsabilidad unica: registrar un prestamo disminuyendo el stock
 * disponible cuando exista disponibilidad. Sin impresiones por consola.
 */
public class RegistradorPrestamo {

    public boolean puedePrestar(int cantidadDisponible) {
        return cantidadDisponible > 0;
    }

    public int registrar(int cantidadDisponible) {
        if (!puedePrestar(cantidadDisponible)) {
            return cantidadDisponible;
        }
        return cantidadDisponible - 1;
    }
}