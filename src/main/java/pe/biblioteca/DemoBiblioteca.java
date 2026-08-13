package pe.biblioteca;

import pe.biblioteca.modelo.Prestamo;
import pe.biblioteca.modelo.ResultadoPrestamo;
import pe.biblioteca.original.GestionBibliotecaEspagueti;
import pe.biblioteca.servicio.RegistradorPrestamo;
import pe.biblioteca.servicio.ServicioPrestamos;

import java.time.LocalDate;

/**
 * Demo de equivalencia funcional: muestra que el codigo refactorizado
 * produce EXACTAMENTE los mismos valores que el codigo espagueti original
 * para los mismos datos de entrada (regla de oro de la refactorizacion).
 */
public class DemoBiblioteca {

    public static void main(String[] args) {
        LocalDate vencimiento = LocalDate.of(2026, 8, 1);
        LocalDate devolucion = LocalDate.of(2026, 8, 6);

        System.out.println("--- VERSION ORIGINAL (espagueti) ---");
        GestionBibliotecaEspagueti espagueti = new GestionBibliotecaEspagueti();
        double multaOriginal = espagueti.proceso("Carlos", 5, 4, vencimiento, devolucion, "VIP");

        System.out.println();
        System.out.println("--- VERSION REFACTORIZADA (modular) ---");
        ServicioPrestamos servicio = new ServicioPrestamos();
        ResultadoPrestamo resultado = servicio.procesarDevolucion(
                new Prestamo("Carlos", "VIP", vencimiento, devolucion));

        RegistradorPrestamo registrador = new RegistradorPrestamo();
        int stockRestante = registrador.registrar(5);

        System.out.println("Multa (original) : " + multaOriginal);
        System.out.println("Multa (refactor)  : " + resultado.montoMulta());
        System.out.println("Estado           : " + resultado.estado());
        System.out.println("Dias de retraso  : " + resultado.diasRetraso());
        System.out.println("Stock restante   : " + stockRestante);
    }
}