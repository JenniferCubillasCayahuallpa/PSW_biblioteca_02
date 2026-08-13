package pe.biblioteca.servicio;

import org.junit.jupiter.api.Test;
import pe.biblioteca.modelo.Prestamo;
import pe.biblioteca.modelo.ResultadoPrestamo;
import pe.biblioteca.modelo.ResultadoPrestamo.EstadoPrestamo;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Suite de pruebas del flujo completo de devolucion con patron AAA.
 * Cubre: caso exitoso (devolucion puntual), flujo alternativo (VIP con
 * retraso y descuento) y caso limite (lector regular sin beneficio).
 */
class ServicioPrestamosTest {

    private final ServicioPrestamos servicio = new ServicioPrestamos();

    @Test
    void casoExitoso_devolucionPuntualMarcaDevueltoSinMulta() {
        // ARRANGE
        Prestamo prestamo = new Prestamo("Juan", "REGULAR",
                LocalDate.of(2026, 8, 1), LocalDate.of(2026, 8, 1));

        // ACT
        ResultadoPrestamo resultado = servicio.procesarDevolucion(prestamo);

        // ASSERT
        assertEquals(EstadoPrestamo.DEVUELTO, resultado.estado());
        assertEquals(0, resultado.diasRetraso());
        assertEquals(0.0, resultado.montoMulta(), 0.001);
    }

    @Test
    void casoAlternativo_lectorVipConRetrasoRecibeMultaConDescuento() {
        // ARRANGE
        Prestamo prestamo = new Prestamo("Carlos", "VIP",
                LocalDate.of(2026, 8, 1), LocalDate.of(2026, 8, 4));

        // ACT
        ResultadoPrestamo resultado = servicio.procesarDevolucion(prestamo);

        // ASSERT
        assertEquals(EstadoPrestamo.VENCIDO, resultado.estado());
        assertEquals(3, resultado.diasRetraso());
        assertEquals(2.40, resultado.montoMulta(), 0.001);
    }

    @Test
    void casoLimite_lectorRegularSinBeneficioPagaMultaCompleta() {
        // ARRANGE
        Prestamo prestamo = new Prestamo("Ana", "REGULAR",
                LocalDate.of(2026, 8, 1), LocalDate.of(2026, 8, 6));

        // ACT
        ResultadoPrestamo resultado = servicio.procesarDevolucion(prestamo);

        // ASSERT
        assertEquals(EstadoPrestamo.VENCIDO, resultado.estado());
        assertEquals(5, resultado.diasRetraso());
        assertEquals(5.00, resultado.montoMulta(), 0.001);
    }
}