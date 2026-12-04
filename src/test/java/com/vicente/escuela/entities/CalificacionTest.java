package com.vicente.escuela.entities;

import com.vicente.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class CalificacionTest {
    private static final Logger log = LoggerFactory.getLogger(CalificacionTest.class);

    // Verifica que la creación guarde la nota y la asigne a la inscripción.
    @Test void crear_valorValido_retornaCalificacionYAsignaRelacion() {
        // Arrange
        Inscripcion inscripcion = inscripcion();
        BigDecimal nota = new BigDecimal("8.5");

        // Act
        Calificacion calificacion = Calificacion.crear(inscripcion, nota);

        // Assert
        assertEquals(nota, calificacion.getCalificacion());
        assertSame(calificacion, inscripcion.getCalificacion());
        log.info("Resultado: calificación registrada = {}", calificacion.getCalificacion());
    }

    // Verifica que la creación rechace una calificación nula.
    @Test void crear_valorNulo_lanzaDatoInvalidoException() {
        // Arrange
        Inscripcion inscripcion = inscripcion();

        // Act + Assert: una calificación nula debe ser rechazada.
        assertThrows(DatoInvalidoException.class,
                () -> Calificacion.crear(inscripcion, null));
        log.info("Resultado: creación de calificación rechazada por valor nulo");
    }

    // Verifica que la actualización cambie la nota y reasigne la inscripción.
    @Test void actualizar_valorValido_actualizaCalificacion() {
        // Arrange
        Inscripcion inscripcionOriginal = inscripcion();
        Calificacion calificacion = Calificacion.crear(inscripcionOriginal, new BigDecimal("7.0"));
        Inscripcion nuevaInscripcion = inscripcion();
        BigDecimal nuevaNota = new BigDecimal("9.0");

        // Act
        calificacion.actualizar(nuevaInscripcion, nuevaNota);

        // Assert
        assertEquals(nuevaNota, calificacion.getCalificacion());
        assertSame(nuevaInscripcion, calificacion.getInscripcion());
        assertSame(calificacion, nuevaInscripcion.getCalificacion());
        assertNull(inscripcionOriginal.getCalificacion());
        log.info("Resultado: calificación actualizada a {} y reasignada a otra inscripción",
                calificacion.getCalificacion());
    }

    // Verifica que una nota nula se rechace y conserve la calificación original.
    @Test void actualizar_valorNulo_lanzaDatoInvalidoException() {
        // Arrange
        Inscripcion inscripcionOriginal = inscripcion();
        Calificacion calificacion = Calificacion.crear(inscripcionOriginal, new BigDecimal("7.0"));
        Inscripcion nuevaInscripcion = inscripcion();

        // Act + Assert: una nota nula debe ser rechazada.
        assertThrows(DatoInvalidoException.class,
                () -> calificacion.actualizar(nuevaInscripcion, null));

        // Assert: la nota y las relaciones anteriores se conservan tras el fallo.
        assertEquals(new BigDecimal("7.0"), calificacion.getCalificacion());
        assertSame(inscripcionOriginal, calificacion.getInscripcion());
        assertSame(calificacion, inscripcionOriginal.getCalificacion());
        assertNull(nuevaInscripcion.getCalificacion());
        log.info("Resultado: actualización rechazada; se conserva calificación {} en inscripción original",
                calificacion.getCalificacion());
    }


    //-------------------------------------------------------------------
    private Inscripcion inscripcion() {
        Alumno a = Alumno.crear("Carla", "López", "Díaz");
        Grupo g = Grupo.crear("2026-01", Curso.crear("Matemáticas I", null, 6),
                Maestro.crear("Ana", "Pérez", "López", "ana@escuela.com", "5512345678"),
                Aula.crear("Aula 101", 30));
        return Inscripcion.crear(a, g);
    }
}
