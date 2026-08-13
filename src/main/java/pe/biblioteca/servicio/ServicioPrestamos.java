package pe.biblioteca.servicio;

import pe.biblioteca.modelo.Prestamo;
import pe.biblioteca.modelo.ResultadoPrestamo;
import pe.biblioteca.modelo.ResultadoPrestamo.EstadoPrestamo;

/**
 * Orquestador del flujo de devolucion. Delega el calculo en clases
 * pequenas y especializadas y retorna un resultado inmutable, lo que
 * permite probar el flujo completo sin acoplarse a consola o base de datos.
 */
public class ServicioPrestamos {

    private final CalculadorDiasRetraso calculadorDiasRetraso;
    private final CalculadorMulta calculadorMulta;

    public ServicioPrestamos() {
        this(new CalculadorDiasRetraso(), new CalculadorMulta());
    }

    public ServicioPrestamos(CalculadorDiasRetraso calculadorDiasRetraso,
                             CalculadorMulta calculadorMulta) {
        this.calculadorDiasRetraso = calculadorDiasRetraso;
        this.calculadorMulta = calculadorMulta;
    }

    public ResultadoPrestamo procesarDevolucion(Prestamo prestamo) {
        int diasRetraso = calculadorDiasRetraso.calcular(
                prestamo.fechaVencimiento(), prestamo.fechaDevolucion());

        double montoMulta = calculadorMulta.calcular(
                prestamo.tipoLector(), diasRetraso, CalculadorMulta.TASA_POR_DIA);

        EstadoPrestamo estado = diasRetraso > 0
                ? EstadoPrestamo.VENCIDO
                : EstadoPrestamo.DEVUELTO;

        return new ResultadoPrestamo(estado, diasRetraso, montoMulta);
    }
}