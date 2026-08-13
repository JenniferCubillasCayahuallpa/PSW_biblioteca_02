package pe.biblioteca.servicio;

/**
 * Responsabilidad unica: calcular el monto de la multa.
 * Aislada de consola y de cualquier persistencia, es 100% testeable.
 *
 * Reglas (equivalentes al codigo original):
 *  - diasRetraso <= 0 o montoPorDia <= 0  -> sin multa (caso limite)
 *  - lector VIP recibe un 20% de descuento (flujo alternativo)
 */
public class CalculadorMulta {

    public static final double TASA_POR_DIA = 1.00;

    private static final double DESCUENTO_VIP = 0.80;

    public double calcular(int diasRetraso, double montoPorDia) {
        if (diasRetraso <= 0 || montoPorDia <= 0) {
            return 0.0;
        }
        return diasRetraso * montoPorDia;
    }

    public double calcular(String tipoLector, int diasRetraso, double montoPorDia) {
        double subtotal = calcular(diasRetraso, montoPorDia);
        if ("VIP".equals(tipoLector)) {
            return subtotal * DESCUENTO_VIP;
        }
        return subtotal;
    }
}