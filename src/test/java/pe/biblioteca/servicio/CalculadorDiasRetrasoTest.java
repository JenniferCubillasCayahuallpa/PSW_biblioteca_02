package pe.biblioteca.servicio;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Suite de pruebas para CalculadorDiasRetraso con patron AAA.
 * Cubre: caso exitoso (happy path) y casos limite (mismo dia, dias antes,
 * fechas nulas).
 */
class CalculadorDiasRetrasoTest {

    private final CalculadorDiasRetraso calculador = new CalculadorDiasRetraso();

    @Test
    void casoExitoso_devolucionTresDiasDespuesDelVencimiento() {
        // ARRANGE
        LocalDate fechaVencimiento = LocalDate.of(2026, 8, 1);
        LocalDate fechaDevolucion = LocalDate.of(2026, 8, 4);

        // ACT
        int resultado = calculador.calcular(fechaVencimiento, fechaDevolucion);

        // ASSERT
        assertEquals(3, resultado);
    }

    @Test
    void casoLimite_devolucionElMismoDiaDelVencimiento() {
        // ARRANGE
        LocalDate fechaVencimiento = LocalDate.of(2026, 8, 1);
        LocalDate fechaDevolucion = LocalDate.of(2026, 8, 1);

        // ACT
        int resultado = calculador.calcular(fechaVencimiento, fechaDevolucion);

        // ASSERT
        assertEquals(0, resultado);
    }

    @Test
    void casoLimite_devolucionAntesDelVencimiento() {
        // ARRANGE
        LocalDate fechaVencimiento = LocalDate.of(2026, 8, 1);
        LocalDate fechaDevolucion = LocalDate.of(2026, 7, 28);

        // ACT
        int resultado = calculador.calcular(fechaVencimiento, fechaDevolucion);

        // ASSERT
        assertEquals(0, resultado);
    }

    @Test
    void casoLimite_fechasNulasNoGeneranRetraso() {
        // ARRANGE
        LocalDate fechaVencimiento = null;
        LocalDate fechaDevolucion = null;

        // ACT
        int resultado = calculador.calcular(fechaVencimiento, fechaDevolucion);

        // ASSERT
        assertEquals(0, resultado);
    }
}