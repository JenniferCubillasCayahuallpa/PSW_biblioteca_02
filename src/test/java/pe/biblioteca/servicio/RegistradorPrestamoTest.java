package pe.biblioteca.servicio;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Suite de pruebas para RegistradorPrestamo con patron AAA.
 * Cubre: caso exitoso (stock disponible) y caso limite (sin stock).
 */
class RegistradorPrestamoTest {

    private final RegistradorPrestamo registrador = new RegistradorPrestamo();

    @Test
    void casoExitoso_decrementaElStockDisponibleAlRegistrarPrestamo() {
        // ARRANGE
        int cantidadDisponible = 5;

        // ACT
        int nuevoStock = registrador.registrar(cantidadDisponible);

        // ASSERT
        assertEquals(4, nuevoStock);
    }

    @Test
    void casoExitoso_conStockPermitePrestar() {
        // ARRANGE
        int cantidadDisponible = 1;

        // ACT
        boolean puedePrestar = registrador.puedePrestar(cantidadDisponible);

        // ASSERT
        assertTrue(puedePrestar);
    }

    @Test
    void casoLimite_sinStockNoDecrementaLaCantidadDisponible() {
        // ARRANGE
        int cantidadDisponible = 0;

        // ACT
        int nuevoStock = registrador.registrar(cantidadDisponible);

        // ASSERT
        assertEquals(0, nuevoStock);
    }

    @Test
    void casoLimite_stockInsuficienteNoPermitePrestar() {
        // ARRANGE
        int cantidadDisponible = 0;

        // ACT
        boolean puedePrestar = registrador.puedePrestar(cantidadDisponible);

        // ASSERT
        assertFalse(puedePrestar);
    }
}