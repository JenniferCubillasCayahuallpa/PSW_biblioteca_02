package pe.biblioteca.modelo;

/**
 * Resultado del procesamiento de una devolucion. Retornar la respuesta
 * en un objeto permite aserciones directas sin efectos secundarios.
 */
public record ResultadoPrestamo(
        EstadoPrestamo estado,
        int diasRetraso,
        double montoMulta
) {

    public enum EstadoPrestamo {
        PRESTADO, DEVUELTO, VENCIDO
    }
}