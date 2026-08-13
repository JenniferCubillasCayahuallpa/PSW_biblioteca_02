package pe.biblioteca.servicio;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Suite de pruebas para CalculadorMulta con patron AAA.
 * Cubre: caso exitoso (happy path), flujo alternativo (VIP) y
 * casos limite (cero, negativos, tasa en cero).
 */
class CalculadorMultaTest {

    private final CalculadorMulta calculador = new CalculadorMulta();

    @Test
    void casoExitoso_devolucionConRetrasoGeneraMultaEstandar() {
        // ARRANGE
        int diasRetraso = 5;
        double montoPorDia = CalculadorMulta.TASA_POR_DIA;

        // ACT
        double resultado = calculador.calcular(diasRetraso, montoPorDia);

        // ASSERT
        assertEquals(5.00, resultado, 0.001);
    }

    @Test
    void casoAlternativo_lectorVipRecibeVeintePorCientoDeDescuentoEnMulta() {
        // ARRANGE
        String tipoLector = "VIP";
        int diasRetraso = 5;
        double montoPorDia = CalculadorMulta.TASA_POR_DIA;

        // ACT
        double resultado = calculador.calcular(tipoLector, diasRetraso, montoPorDia);

        // ASSERT
        assertEquals(4.00, resultado, 0.001);
    }

    @Test
    void casoLimite_sinDiasDeRetrasoNoGeneraMulta() {
        // ARRANGE
        int diasRetraso = 0;
        double montoPorDia = CalculadorMulta.TASA_POR_DIA;

        // ACT
        double resultado = calculador.calcular(diasRetraso, montoPorDia);

        // ASSERT
        assertEquals(0.0, resultado, 0.001);
    }

    @Test
    void casoLimite_diasDeRetrasoNegativosNoGeneranMulta() {
        // ARRANGE
        int diasRetraso = -3;
        double montoPorDia = CalculadorMulta.TASA_POR_DIA;

        // ACT
        double resultado = calculador.calcular(diasRetraso, montoPorDia);

        // ASSERT
        assertEquals(0.0, resultado, 0.001);
    }

    @Test
    void casoLimite_montoPorDiaEnCeroNoGeneraMulta() {
        // ARRANGE
        int diasRetraso = 5;
        double montoPorDia = 0.0;

        // ACT
        double resultado = calculador.calcular(diasRetraso, montoPorDia);

        // ASSERT
        assertEquals(0.0, resultado, 0.001);
    }
}