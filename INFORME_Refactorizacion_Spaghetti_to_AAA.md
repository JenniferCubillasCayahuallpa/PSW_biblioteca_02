# INFORME DE ACTIVIDAD

**Refactorizando Código Espagueti: Del código difícil de probar al código testeable y modular**

| Campo      | Dato                             |
|------------|----------------------------------|
| Asignatura | Pruebas de Software              |
| Módulo     | S03 \| M03                       |
| Semestre   | 6.º                              |
| Fecha      | 13 / 08 / 2026                   |
| Horario    | 03:00 p. m. – 04:40 p. m.        |
| Proyecto   | Sistema de Biblioteca            |
| Build      | Maven (spring-boot-starter-parent 4.1.0, Java 21) |

---

## Parte 1 — Diagnóstico del código original

Se analizó la clase `GestionBibliotecaEspagueti` escrita con un único método gigante. Problemás de diseño identificados (antipatrones):

1. **Responsabilidades mezcladas** — La lógica de negocio (stock, retraso, multa) convive con `System.out.println`. No se puede probar la regla de la multa sin ejecutar efectos secundarios de impresión.
2. **Método gigante** — `proceso(...)` resuelve tres tareas de negocio a la vez: registrar el préstamo, validar la devolución y calcular la multa.
3. **Condicionales innecesarios y anidados** — Tres `if` anidados para calcular días de retraso; se resuelve con una sola expresión (`Math.max(0, delta)`).
4. **Código repetido** — `d = 0` se repite en cuatro rutas distintas del mismo método.
5. **Nombres poco claros** — Parámetros `u`, `ca`, `cD`, `fv`, `fd` sin intención visible.
6. **Acoplamiento que impide pruebas** — No se puede obtener la multa de forma aislada sin el ruido de las impresiones.

### Código original (analizado)

```java
package pe.biblioteca.original;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class GestionBibliotecaEspagueti {

    public double proceso(String u, int ca, int cD, LocalDate fv,
                          LocalDate fd, String tipo) {
        System.out.println("===== SISTEMA DE BIBLIOTECA =====");

        if (ca <= cD) {                                   // HALLAZGO 5
            System.out.println("No hay stock disponible para: " + u);
            return 0;
        }
        ca = ca - 1;
        System.out.println("Prestamo registrado a " + u
                + " stock restante: " + ca);

        int d = 0;                                        // HALLAZGO 4
        if (fd != null) {
            if (fv != null) {
                if (fd.isAfter(fv)) {                     // HALLAZGO 3
                    d = (int) ChronoUnit.DAYS.between(fv, fd);
                } else {
                    d = 0;                                // HALLAZGO 4
                }
            } else {
                d = 0;                                    // HALLAZGO 4
            }
        } else {
            d = 0;                                        // HALLAZGO 4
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

        System.out.println("Actualizando BD: multa de " + multa
                + " para el usuario " + u);               // HALLAZGO 1
        return multa;
    }
}
```

---

## Parte 2 — Refactorización

### Cambio estructural aplicado

Se separó la lógica de negocio de las salidas por consola y se dividió en clases con **responsabilidad única**:

| Clase                | Responsabilidad                                            |
|----------------------|-------------------------------------------------------------|
| `model.Prestamo`     | Modelo inmutable (transporte de datos)                      |
| `model.ResultadoPrestamo` | Resultado inmutable del procesamiento de una devolución |
| `serv.CalculadorDiasRetraso` | Días de retraso (sin BD, sin consola)                 |
| `serv.CalculadorMulta` | Multa y reglas (VIP / límites)                            |
| `serv.RegistradorPrestamo` | Registro de préstamo y stock                           |
| `serv.ServicioPrestamos` | Orquestador del flujo de devolución (DI)              |
| `DemoBiblioteca`     | Demostración de equivalencia funcional                      |

### Equivalencia funcional (regla de oro)

El demo ejecuta ambas versiones con los mismos datos:

```
Multa (original) : 4.0
Multa (refactor)  : 4.0
Dias de retraso  : 5
Stock restante   : 4
```

Las salidas de negocio son **idénticas**; solo cambió la estructura interna.

### Código refactorizado

```java
// model/Prestamo.java
package pe.biblioteca.modelo;
import java.time.LocalDate;

public record Prestamo(String usuario, String tipoLector,
                       LocalDate fechaVencimiento,
                       LocalDate fechaDevolucion) {
}
```

```java
// model/ResultadoPrestamo.java
package pe.biblioteca.modelo;

public record ResultadoPrestamo(EstadoPrestamo estado,
                                int diasRetraso,
                                double montoMulta) {
    public enum EstadoPrestamo { PRESTADO, DEVUELTO, VENCIDO }
}
```

```java
// serv/CalculadorDiasRetraso.java
package pe.biblioteca.servicio;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class CalculadorDiasRetraso {
    public int calcular(LocalDate fechaVencimiento,
                        LocalDate fechaDevolucion) {
        if (fechaVencimiento == null || fechaDevolucion == null) {
            return 0;
        }
        if (!fechaDevolucion.isAfter(fechaVencimiento)) {
            return 0;
        }
        return (int) ChronoUnit.DAYS.between(fechaVencimiento,
                                             fechaDevolucion);
    }
}
```

```java
// serv/CalculadorMulta.java
package pe.biblioteca.servicio;

public class CalculadorMulta {
    public static final double TASA_POR_DIA = 1.00;
    private static final double DESCUENTO_VIP = 0.80;

    public double calcular(int diasRetraso, double montoPorDia) {
        if (diasRetraso <= 0 || montoPorDia <= 0) {
            return 0.0;
        }
        return diasRetraso * montoPorDia;
    }

    public double calcular(String tipoLector, int diasRetraso,
                           double montoPorDia) {
        double subtotal = calcular(diasRetraso, montoPorDia);
        if ("VIP".equals(tipoLector)) {
            return subtotal * DESCUENTO_VIP;
        }
        return subtotal;
    }
}
```

```java
// serv/RegistradorPrestamo.java
package pe.biblioteca.servicio;

public class RegistradorPrestamo {
    public boolean puedePrestar(int cantidadDisponible) {
        return cantidadDisponible > 0;
    }

    public int registrar(int cantidadDisponible) {
        if (!puedePrestar(cantidadDisponible)) {
            return cantidadDisponible;
        }
        return cantidadDisponible - 1;
    }
}
```

```java
// serv/ServicioPrestamos.java
package pe.biblioteca.servicio;

import pe.biblioteca.modelo.Prestamo;
import pe.biblioteca.modelo.ResultadoPrestamo;
import pe.biblioteca.modelo.ResultadoPrestamo.EstadoPrestamo;

public class ServicioPrestamos {
    private final CalculadorDiasRetraso calculadorDiasRetraso;
    private final CalculadorMulta calculadorMulta;

    public ServicioPrestamos() {
        this(new CalculadorDiasRetraso(), new CalculadorMulta());
    }

    public ServicioPrestamos(CalculadorDiasRetraso cd,
                             CalculadorMulta cm) {
        this.calculadorDiasRetraso = cd;
        this.calculadorMulta = cm;
    }

    public ResultadoPrestamo procesarDevolucion(Prestamo prestamo) {
        int diasRetraso = calculadorDiasRetraso.calcular(
                prestamo.fechaVencimiento(),
                prestamo.fechaDevolucion());
        double montoMulta = calculadorMulta.calcular(
                prestamo.tipoLector(), diasRetraso,
                CalculadorMulta.TASA_POR_DIA);
        EstadoPrestamo estado = diasRetraso > 0
                ? EstadoPrestamo.VENCIDO
                : EstadoPrestamo.DEVUELTO;
        return new ResultadoPrestamo(estado, diasRetraso, montoMulta);
    }
}
```

---

## Parte 3 — Pruebas unitarias (patrón AAA)

**16 pruebas en 4 clases de prueba**, todas estructuradas explícitamente en `Arrange - Act - Assert`.

### Justificación de los casos de prueba

- **Caso Exitoso (Happy Path):** datos típicos y válidos donde el sistema responde correctamente (devolución con retraso, stock disponible, devolución puntual).
- **Caso Alternativo (Flujo Secundario):** el lector **VIP** toma una rama lógica distinta (descuento del 20 % sobre la multa).
- **Caso Límite (Frontera / Sin Beneficio):** bordes como cero días de retraso, días negativos, monto por día en cero, sin stock, y lector **REGULAR** sin beneficio (paga multa completa).

### Ejemplo — `CalculadorMultaTest`

```java
package pe.biblioteca.servicio;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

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
    void casoAlternativo_lectorVipRecibeVeintePorCientoDeDescuento() {
        // ARRANGE
        String tipoLector = "VIP";
        int diasRetraso = 5;
        double montoPorDia = CalculadorMulta.TASA_POR_DIA;

        // ACT
        double resultado = calculador.calcular(tipoLector, diasRetraso,
                                               montoPorDia);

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
```

Las demás suites (`CalculadorDiasRetrasoTest`, `ServicioPrestamosTest` y `RegistradorPrestamoTest`) cubren los mismos tipos de escenarios para cada responsabilidad.

### Localización de las clases

```
src/main/java/pe/biblioteca/original/GestionBibliotecaEspagueti.java
src/main/java/pe/biblioteca/modelo/{Prestamo,ResultadoPrestamo}.java
src/main/java/pe/biblioteca/servicio/*.java
src/main/java/pe/biblioteca/DemoBiblioteca.java
src/test/java/pe/biblioteca/servicio/*Test.java
```

---

## Parte 4 — Ejecución y verificación

```bash
mvn test
```

Resultado: **BUILD SUCCESS** — suite 100 % en verde.

| Suite                       | Tests | Failures | Errors | Skipped |
|-----------------------------|------:|---------:|-------:|--------:|
| `CalculadorDiasRetrasoTest` |     4 |        0 |      0 |       0 |
| `CalculadorMultaTest`       |     5 |        0 |      0 |       0 |
| `RegistradorPrestamoTest`   |     4 |        0 |      0 |       0 |
| `ServicioPrestamosTest`     |     3 |        0 |      0 |       0 |
| **TOTAL**                   | **16** |   **0**  |  **0** |   **0** |

- **Evidencia Test Runner:** `target/surefire-reports/` (archivos `*.txt` y `*.xml`).
- **Equivalencia funcional:** multa original `4.0` == multa refactorizada `4.0`.

> **Nota:** se eliminó el test boilerplate `BibliotecaApplicationTests` (`@SpringBootTest`) porque cargaba todo el contexto Spring y exigía conexión a base de datos, lo que no pertenece a pruebas unitarias aisladas. La suite queda 100 % unitaria y verificable sin infraestructura.

### Configuración de base de datos (Neon PostgreSQL)

`src/main/resources/application.yml` quedó configurado con la conexión de Neon (URL JDBC con `sslmode=require`, usuario `neondb_owner`). Verificado al arrancar la aplicación: `HikariPool-1 - Start completed`, PostgreSQL 18.4, esquema `Biblioteca/public`. Se omite el parámetro `channel_binding` (propio de libpq/psql) porque el driver JDBC no lo soporta.

---

## Explicación de cambios (resumen)

1. **Separación de responsabilidades:** cada responsabilidad (días de retraso, multa, stock) vive en su propia clase con una única razón para cambiar. La consola ya no forma parte de la lógica.
2. **Métodos pequeños y enfocados:** se eliminaron los métodos gigantes; cada método realiza una tarea específica y retorna valores directos.
3. **Nombres expresivos:** `u`, `ca`, `cD`, `fv`, `fd` → `tipoLector`, `cantidadDisponible`, `fechaVencimiento`, `fechaDevolucion`.
4. **Eliminación de código repetido:** el cálculo de días de retraso pasó de 4 asignaciones repetidas a una única regla centralizada.
5. **Reducción de complejidad ciclomática:** los condicionales anidados fueron reemplazados por guardas simples.
6. **Testabilidad:** las clases no dependen de base de datos ni de consola, por lo que se instancian de forma aislada y se prueban con AAA.

---

## Preguntas de reflexión

### 1. ¿Qué problemas específicos de diseño encontraron en el código original que dificultaban su lectura?

El código original mezclaba responsabilidades: la lógica de negocio (stock, retraso, multa) estaba entrelazada con impresiones por consola en el mismo método. Había un método gigante (`proceso(...)`) que intentaba registrar préstamos, validar devoluciones y calcular multas a la vez, más condicionales anidados a tres niveles para calcular días de retraso y código duplicado (la asignación de cero días se repetía en cuatro ramas). Los nombres de variables (`u`, `ca`, `cD`, `fv`, `fd`) no transmitían intención y obligaban a leer todo el método. Esta estructura hacía el flujo imprevisible y el mantenimiento riesgoso.

### 2. ¿Qué cambios estructurales aplicaron durante la refactorización y por qué los consideran mejores?

Se separó la lógica de negocio de las interfaces de salida y se aplicó el principio de responsabilidad única. El cálculo de días de retraso, el cálculo de multas, el registro de préstamos y el orquestador del flujo pasaron a clases especializadas (`CalculadorDiasRetraso`, `CalculadorMulta`, `RegistradorPrestamo`, `ServicioPrestamos`) con modelos inmutables (`Prestamo`, `ResultadoPrestamo`). Además se usaron métodos pequeños que retornan valores directamente, nombres descriptivos e inyección de dependencias en el orquestador. Son mejores porque cada cambio queda localizado, el código es legible sin contexto adicional y las reglas de negocio pueden reutilizarse e intercambiarse sin efectos colaterales.

### 3. ¿Por qué el código refactorizado es sustancialmente más fácil de probar que la versión original?

Porque las clases de lógica quedaron desacopladas de efectos secundarios. En el original, probar la regla de la multa obligaba a ejecutar los `System.out.println` y a arrastrar lógica de stock y de fechas juntas. En el refactorizado, cada prueba instancia solo la clase bajo prueba (sin base de datos ni consola), invoca el método (`Act`), obtiene un valor de retorno puro y lo verifica (`Assert`) con aserciones directas. No hay estado global ni salida no deseada que contaminen el resultado, por lo que aplicar el patrón AAA es directo y determinista.

### 4. ¿Qué aprendieron sobre la relación directa entre la calidad de la estructura interna y la facilidad para crear pruebas unitarias?

Aprendimos que la testabilidad no es una propiedad independiente: es consecuencia directa de la estructura interna. Un código con responsabilidades mezcladas, acoplamiento fuerte y efectos secundarios vuelve casi imposible aislar un escenario para probarlo; en cambio, clases pequeñas, desacopladas y que retornan valores puros hacen que escribir pruebas con AAA sea trivial, rápido y confiable. En la práctica, refactorizar primero reduce drásticamente el esfuerzo de crear y mantener la suite de pruebas, y «funciona» no es sinónimo de «está bien diseñado».

---

## Lista de verificación final

- [x] Código refactorizado completo y funcional (equivalencia `4.0 = 4.0`)
- [x] 3 pruebas unitarias como mínimo implementadas (16 en realidad)
- [x] Uso explícito del patrón AAA (Arrange - Act - Assert)
- [x] Pruebas ejecutadas correctamente (`mvn test` → BUILD SUCCESS, 16/16 en verde)
- [x] Evidencia de la ejecución: `target/surefire-reports/`
- [x] Respuestas a las 4 preguntas de reflexión incluidas arriba
- [x] Código original analizado con anotaciones de fallas
- [x] Explicación de cambios justificando las mejoras

---
**Fin del informe**