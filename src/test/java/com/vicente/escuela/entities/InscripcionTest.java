package com.vicente.escuela.entities;

import com.vicente.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class InscripcionTest {
    private static final Logger log = LoggerFactory.getLogger(InscripcionTest.class);

    // Verifica que la inscripción conserve alumno y grupo y asigne la fecha actual.
    @Test void crear_alumnoYGrupoValidos_retornaInscripcionConFechaDeHoy() {
        // Arrange
        Alumno alumno = alumno();
        Grupo grupo = grupo();

        // Act
        Inscripcion inscripcion = Inscripcion.crear(alumno, grupo);

        // Assert
        assertSame(alumno, inscripcion.getAlumno());
        assertSame(grupo, inscripcion.getGrupo());
        assertEquals(LocalDate.now(), inscripcion.getFechaInscripcion());
        log.info("Resultado: inscripción creada para {} en fecha {}",
                alumno.obtenerNombreCompleto(), inscripcion.getFechaInscripcion());
    }

    // Verifica que no se pueda crear una inscripción sin alumno.
    @Test void crear_alumnoNulo_lanzaDatoInvalidoException() {
        // Arrange
        Grupo grupo = grupo();

        // Act + Assert: el alumno nulo debe ser rechazado.
        assertThrows(DatoInvalidoException.class, () -> Inscripcion.crear(null, grupo));
        log.info("Resultado: creación de inscripción rechazada por alumno nulo");
    }

    // Verifica que la actualización reemplace alumno y grupo.
    @Test void actualizar_datosValidos_actualizaRelaciones() {
        // Arrange
        Inscripcion inscripcion = Inscripcion.crear(alumno(), grupo());
        Alumno nuevoAlumno = Alumno.crear("Luis", "Díaz", "Ruiz");
        Grupo nuevoGrupo = grupo();

        // Act
        inscripcion.actualizar(nuevoAlumno, nuevoGrupo);

        // Assert
        assertSame(nuevoAlumno, inscripcion.getAlumno());
        assertSame(nuevoGrupo, inscripcion.getGrupo());
        log.info("Resultado: inscripción actualizada para {} en periodo {}",
                nuevoAlumno.obtenerNombreCompleto(), nuevoGrupo.getPeriodo());
    }

    // Verifica que un grupo nulo se rechace y se conserve la relación anterior.
    @Test void actualizar_grupoNulo_lanzaDatoInvalidoException() {
        // Arrange
        Grupo grupoOriginal = grupo();
        Inscripcion inscripcion = Inscripcion.crear(alumno(), grupoOriginal);
        Alumno nuevoAlumno = alumno();

        // Act + Assert: el grupo nulo debe ser rechazado.
        assertThrows(DatoInvalidoException.class,
                () -> inscripcion.actualizar(nuevoAlumno, null));

        // Assert: el estado anterior se conserva tras el fallo.
        assertSame(grupoOriginal, inscripcion.getGrupo());
        log.info("Resultado: actualización rechazada; se conserva el grupo del periodo {}",
                grupoOriginal.getPeriodo());
    }

    // Verifica que asignar una calificación actualice la relación de la inscripción.
    @Test void asignarCalificacion_calificacionValida_actualizaRelacion() {
        // Arrange
        Inscripcion inscripcion = Inscripcion.crear(alumno(), grupo());
        Calificacion calificacion = Calificacion.builder().build();

        // Act
        inscripcion.asignarCalificacion(calificacion);

        // Assert
        assertSame(calificacion, inscripcion.getCalificacion());
        log.info("Resultado: relación de calificación asignada correctamente a la inscripción");
    }

    //-------------------------------------------------------------------
    private Alumno alumno() { return Alumno.crear(
            "Carla",
            "López",
            "Díaz"); }
    private Grupo grupo() {
        return Grupo.crear("2026-01", Curso.crear("Matemáticas I", null, 6),
                Maestro.crear("Ana",
                        "Pérez",
                        "López",
                        "ana@escuela.com",
                        "5512345678"),
                Aula.crear("Aula 101", 30));
    }
}
