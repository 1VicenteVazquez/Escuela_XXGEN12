package com.vicente.escuela.entities;

import com.vicente.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class AlumnoTest {
    private static final Logger log = LoggerFactory.getLogger(AlumnoTest.class);

    // Verifica que la creación recorte los nombres y asigne la fecha de ingreso.
    @Test void crear_datosValidos_retornaAlumnoConDatosSinEspacios() {
        // Arrange
        String nombre = " Carlos ";
        String apellidoPaterno = " Pérez ";
        String apellidoMaterno = " López ";

        // Act
        Alumno alumno = Alumno.crear(
                nombre,
                apellidoPaterno,
                apellidoMaterno);

        // Assert
        assertAll(() -> assertEquals(
                "Carlos", alumno.getNombre()),
                () -> assertEquals(
                        "Pérez", alumno.getApellidoPaterno()),
                () -> assertEquals(
                        "López", alumno.getApellidoMaterno()),
                () -> assertNotNull(
                        alumno.getFechaIngreso()));
        log.info("Resultado: alumno creado {} {} {}", alumno.getNombre(), alumno.getApellidoPaterno(), alumno.getApellidoMaterno());
    }

    // Verifica que la creación rechace un nombre vacío.
    @Test void crear_nombreVacio_lanzaDatoInvalidoException() {
        // Arrange
        String nombre = " ";

        // Act + Assert: crear debe rechazar el nombre vacío.
        assertThrows(DatoInvalidoException.class, () -> Alumno.crear(
                nombre,
                "Pérez",
                "López"));
        log.info("Resultado: creación rechazada por nombre vacío");
    }

    // Verifica que un cambio en los datos personales se detecte.
    @Test void cambioEnDatos_nombreDistinto_retornaTrue() {
        // Arrange
        Alumno alumno = alumno();

        // Act
        boolean cambioDetectado = alumno.cambioEnDatos(
                "Carlos",
                "Pérez",
                "López");

        // Assert
        assertTrue(cambioDetectado);
        log.info("Resultado: cambio detectado = {}", cambioDetectado);
    }

    // Verifica que los mismos datos personales no cuenten como un cambio.
    @Test void cambioEnDatos_mismosDatos_retornaFalse() {
        // Arrange
        Alumno alumno = alumno();

        // Act
        boolean cambioDetectado = alumno.cambioEnDatos(
                "Carla",
                "López",
                "Díaz");

        // Assert
        assertFalse(cambioDetectado);
        log.info("Resultado: cambio detectado = {}", cambioDetectado);
    }

    // Verifica que no se acepten datos personales obligatorios vacíos.
    @Test void cambioEnDatos_apellidoPaternoVacio_lanzaDatoInvalidoException() {
        // Arrange
        Alumno alumno = alumno();

        // Act + Assert: el apellido paterno vacío debe ser rechazado.
        assertThrows(DatoInvalidoException.class, () -> alumno.cambioEnDatos(
                "Carla",
                " ",
                "Díaz"));
        log.info("Resultado: cambio rechazado por apellido paterno vacío");
    }

    // Verifica que el correo y la matrícula se normalicen al asignarlos.
    @Test void asignarDatosAcademicos_datosValidos_asignaEmailEnMinusculasYMatriculaSinEspacios() {
        // Arrange
        Alumno alumno = Alumno.crear(
                "Carla",
                "López",
                "Díaz");

        // Act
        alumno.asignarDatosAcademicos(" CARLA@ALUMNOS.COM ", " A202500001 ");

        // Assert
        assertAll(() -> assertEquals("carla@alumnos.com", alumno.getEmail()),
                () -> assertEquals("A202500001", alumno.getMatricula()));
        log.info("Resultado: email = {}, matrícula = {}", alumno.getEmail(), alumno.getMatricula());
    }

    // Verifica que se rechace una matrícula que no tenga diez caracteres.
    @Test void asignarDatosAcademicos_matriculaDeLongitudDistintaA10_lanzaDatoInvalidoException() {
        // Arrange
        Alumno alumno = Alumno.crear("Carla",
                "López",
                "Díaz");

        // Act + Assert: una matrícula con longitud incorrecta debe ser rechazada.
        assertThrows(DatoInvalidoException.class,
                () -> alumno.asignarDatosAcademicos("carla@alumnos.com", "A123"));
        log.info("Resultado: asignación rechazada por matrícula con longitud incorrecta");
    }

    // Verifica que la actualización cambie y normalice los datos del alumno.
    @Test void actualizar_datosValidos_actualizaDatosPersonalesYAcademicos() {
        // Arrange
        Alumno alumno = alumno();

        // Act
        alumno.actualizar("Carlos",
                "Pérez",
                "López",
                " CARLOS@ALUMNOS.COM ",
                "A202500002");

        // Assert
        assertAll(() -> assertEquals("Carlos Pérez López", alumno.obtenerNombreCompleto()),
                () -> assertEquals("carlos@alumnos.com", alumno.getEmail()),
                () -> assertEquals("A202500002", alumno.getMatricula()));
        log.info("Resultado: alumno actualizado a {}, email = {}, matrícula = {}",
                alumno.obtenerNombreCompleto(), alumno.getEmail(), alumno.getMatricula());
    }

    // Verifica que la actualización rechace un correo vacío.
    @Test void actualizar_emailVacio_lanzaDatoInvalidoException() {
        // Arrange
        Alumno alumno = alumno();

        // Act + Assert: la actualización debe rechazar el correo vacío.
        assertThrows(DatoInvalidoException.class,
                () -> alumno.actualizar(
                        "Carlos",
                        "Pérez",
                        "López",
                        " ",
                        "A202500002"));
        log.info("Resultado: actualización rechazada por email vacío");
    }

    // Verifica que el promedio ignore inscripciones sin calificación.
    @Test void calcularPromedio_conNulosYValores_ignoraNulos() {
        // Arrange
        Alumno alumno = Alumno.builder().inscripciones(List.of(
                Inscripcion.builder().build(),
                Inscripcion.builder().calificacion(Calificacion.builder().build()).build(),
                Inscripcion.builder().calificacion(Calificacion.builder().calificacion(new BigDecimal("8.0")).build()).build(),
                Inscripcion.builder().calificacion(Calificacion.builder().calificacion(new BigDecimal("10.0")).build()).build())).build();

        // Act
        BigDecimal promedio = alumno.calcularPromedio();

        // Assert
        assertEquals(new BigDecimal("9.00"), promedio);
        log.info("Resultado: promedio = {}", promedio);
    }

    // Verifica que el promedio se redondee a dos decimales con HALF_UP.
    @Test void calcularPromedio_resultadoConDecimales_redondeaADosDecimalesHalfUp() {
        // Arrange
        Alumno alumno = Alumno.builder().inscripciones(List.of(
                Inscripcion.builder().calificacion(Calificacion.builder().calificacion(new BigDecimal("8.33")).build()).build(),
                Inscripcion.builder().calificacion(Calificacion.builder().calificacion(new BigDecimal("8.34")).build()).build(),
                Inscripcion.builder().calificacion(Calificacion.builder().calificacion(new BigDecimal("8.335")).build()).build())).build();

        // Act
        BigDecimal promedio = alumno.calcularPromedio();

        // Assert
        assertEquals(new BigDecimal("8.34"), promedio);
        log.info("Resultado: promedio redondeado = {}", promedio);
    }

    // Verifica que el promedio sea cero cuando no hay calificaciones.
    @Test void calcularPromedio_sinCalificaciones_retornaCero() {
        // Arrange
        Alumno alumno = Alumno.builder().inscripciones(List.of()).build();

        // Act
        BigDecimal promedio = alumno.calcularPromedio();

        // Assert
        assertEquals(BigDecimal.ZERO, promedio);
        log.info("Resultado: promedio sin calificaciones = {}", promedio);
    }


    //-------------------------------------------------------------------
    private Alumno alumno() {
        Alumno alumno = Alumno.crear("Carla", "López", "Díaz");
        alumno.asignarDatosAcademicos("carla@alumnos.com", "A202500001");
        return alumno;
    }
}
