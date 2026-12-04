package com.vicente.escuela.entities;

import com.vicente.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import static org.junit.jupiter.api.Assertions.*;

class GrupoTest {
    private static final Logger log = LoggerFactory.getLogger(GrupoTest.class);

    // Verifica que la creación recorte el periodo y conserve sus relaciones.
    @Test void crear_datosValidos_retornaGrupo() {
        // Arrange
        Curso curso = Curso.crear("Matemáticas I", null, 6);
        Maestro maestro = Maestro.crear("Ana", "Pérez", "López", "ana@escuela.com", "5512345678");
        Aula aula = Aula.crear("Aula 101", 30);

        // Act
        Grupo grupo = Grupo.crear(" 2026-01 ", curso, maestro, aula);

        // Assert
        assertEquals("2026-01", grupo.getPeriodo());
        assertSame(curso, grupo.getCurso());
        assertSame(maestro, grupo.getMaestro());
        assertSame(aula, grupo.getAula());
        log.info("Resultado: grupo del periodo {} para curso {}, maestro {} y aula {}",
                grupo.getPeriodo(), curso.getNombre(), maestro.obtenerNombreCompleto(), aula.getNombre());
    }

    // Verifica que la creación rechace un periodo nulo.
    @Test void crear_periodoNulo_lanzaDatoInvalidoException() {
        // Arrange
        Curso curso = Curso.crear("Matemáticas I", null, 6);
        Maestro maestro = Maestro.crear("Ana", "Pérez", "López", "ana@escuela.com", "5512345678");
        Aula aula = Aula.crear("Aula 101", 30);

        // Act + Assert: el periodo nulo debe ser rechazado.
        assertThrows(DatoInvalidoException.class,
                () -> Grupo.crear(null, curso, maestro, aula));
        log.info("Resultado: creación de grupo rechazada por periodo nulo");
    }

    // Verifica que la actualización reemplace el periodo y sus relaciones.
    @Test void actualizar_datosValidos_actualizaCampos() {
        // Arrange
        Curso curso = Curso.crear("Matemáticas I", null, 6);
        Maestro maestro = Maestro.crear("Ana", "Pérez", "López", "ana@escuela.com", "5512345678");
        Aula aula = Aula.crear("Aula 101", 30);
        Grupo grupo = Grupo.crear("2026-01", curso, maestro, aula);
        Curso nuevoCurso = Curso.crear("Física I", null, 8);
        Maestro nuevoMaestro = Maestro.crear("Luis", "Díaz", "Ruiz", "luis@escuela.com", "5587654321");
        Aula nuevaAula = Aula.crear("Laboratorio", 25);

        // Act
        grupo.actualizar("2026-02", nuevoCurso, nuevoMaestro, nuevaAula);

        // Assert
        assertEquals("2026-02", grupo.getPeriodo());
        assertSame(nuevoCurso, grupo.getCurso());
        assertSame(nuevoMaestro, grupo.getMaestro());
        assertSame(nuevaAula, grupo.getAula());
        log.info("Resultado: grupo actualizado al periodo {} con curso {}, maestro {} y aula {}",
                grupo.getPeriodo(), nuevoCurso.getNombre(), nuevoMaestro.obtenerNombreCompleto(), nuevaAula.getNombre());
    }

    // Verifica que la actualización rechace un periodo vacío y conserve el grupo.
    @Test void actualizar_periodoVacio_lanzaDatoInvalidoException() {
        // Arrange
        Curso curso = Curso.crear("Matemáticas I", null, 6);
        Maestro maestro = Maestro.crear("Ana", "Pérez", "López", "ana@escuela.com", "5512345678");
        Aula aula = Aula.crear("Aula 101", 30);
        Grupo grupo = Grupo.crear("2026-01", curso, maestro, aula);

        // Act + Assert: el periodo vacío debe ser rechazado.
        assertThrows(DatoInvalidoException.class,
                () -> grupo.actualizar("", curso, maestro, aula));

        // Assert: el estado original se conserva tras el fallo.
        assertEquals("2026-01", grupo.getPeriodo());
        assertSame(curso, grupo.getCurso());
        log.info("Resultado: actualización rechazada; se conserva el periodo {}", grupo.getPeriodo());
    }
}
