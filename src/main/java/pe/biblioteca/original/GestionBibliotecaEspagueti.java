package pe.biblioteca.original;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * CODIGO ORIGINAL (ESPAGUETI) - SISTEMA DE BIBLIOTECA.
 *
 * Analisis de los problemas de diseno encontrados:
 *
 * [HALLAZGO 1] RESPONSABILIDADES MEZCLADAS
 *   La logica de negocio (stock, retraso, multa) convive con salidas
 *   por consola (System.out.println). No es posible probar la regla de
 *   la multa sin ejecutar efectos secundarios de impresion.
 *
 * [HALLAZGO 2] METODO GIGANTE
 *   `proceso(...)` intenta resolver tres tareas de negocio al mismo
 *   tiempo: registrar el prestamo, validar la devolucion y calcular la
 *   multa, todo dentro de un unico bloque.
 *
 * [HALLAZGO 3] CONDICIONALES INNECESARIOS Y ANIDADOS
 *   Tres ifs anidados para calcular los dias de retraso. El mismo
 *   resultado se obtiene con una unica expresion (Math.max(0, delta)).
 *
 * [HALLAZGO 4] CODIGO REPETIDO
 *   La instruccion `d = 0` se repite en cuatro rutas distintas del
 *   mismo metodo, duplicando logica y aumentando el riesgo de error.
 *
 * [HALLAZGO 5] NOMBRES POCO CLAROS
 *   Parametros como `u`, `ca`, `cD`, `fv`, `fd` no revelan su intencion
 *   y obligan a leer todo el codigo para entenderlos.
 *
 * [HALLAZGO 6] ACOPLAMIENTO IMPEDIDO PARA PRUEBAS
 *   El metodo retorna el valor recien al final, pero cada escenario
 *   imprime en consola. Probar la multa de forma aislada implica
 *   capturar/eliminar ruido de salida o no se puede probar en vacio.
 */
public class GestionBibliotecaEspagueti {

    public double proceso(String u, int ca, int cD, LocalDate fv, LocalDate fd, String tipo) {
        System.out.println("===== SISTEMA DE BIBLIOTECA =====");

        if (ca <= cD) {
            System.out.println("No hay stock disponible para: " + u);
            return 0;
        }
        ca = ca - 1; // registra el prestamo restando stock disponible
        System.out.println("Prestamo registrado a " + u + " stock restante: " + ca);

        int d = 0;
        if (fd != null) {
            if (fv != null) {
                if (fd.isAfter(fv)) {
                    d = (int) ChronoUnit.DAYS.between(fv, fd);
                } else {
                    d = 0;
                }
            } else {
                d = 0;
            }
        } else {
            d = 0;
        }

        double t = 1.00;
        if ("VIP".equals(tipo)) {
            t = 0.80;
        }

        double multa = d * t;
        System.out.println("Dias de retraso: " + d);

        if (d <= 0) {
            System.out.println("Sin multa aplicada.");
            multa = 0;
            return multa;
        } else {
            if (multa > 0) {
                System.out.println("Multa generada: " + multa);
            }
        }

        System.out.println("Actualizando BD: multa de " + multa + " para el usuario " + u);
        return multa;
    }
}