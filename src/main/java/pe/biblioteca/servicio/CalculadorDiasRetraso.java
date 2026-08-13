package pe.biblioteca.servicio;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Responsabilidad unica: calcular los dias de retraso de una devolucion.
 * Reemplaza el bloque de condicionales anidados del codigo original por
 * una unica expresion clara que trata los limites (borde, nulos).
 */
public class CalculadorDiasRetraso {

    public int calcular(LocalDate fechaVencimiento, LocalDate fechaDevolucion) {
        if (fechaVencimiento == null || fechaDevolucion == null) {
            return 0;
        }
        if (!fechaDevolucion.isAfter(fechaVencimiento)) {
            return 0;
        }
        return (int) ChronoUnit.DAYS.between(fechaVencimiento, fechaDevolucion);
    }
}