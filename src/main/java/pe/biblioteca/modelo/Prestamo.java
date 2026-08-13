package pe.biblioteca.modelo;

import java.time.LocalDate;

/**
 * Modelo inmutable de un prestamo. Solo transporta datos; no contiene
 * logica de negocio ni salidas por consola.
 */
public record Prestamo(
        String usuario,
        String tipoLector,
        LocalDate fechaVencimiento,
        LocalDate fechaDevolucion
) {
}