package com.vicente.escuela.entities;

import com.vicente.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import static org.junit.jupiter.api.Assertions.*;

class CursoTest {
    private static final Logger log = LoggerFactory.getLogger(CursoTest.class);

    // Verifica que la creación recorte el nombre y conserve descripción y créditos.
    @Test void crear_datosValidos_retornaCurso() {
        // Arrange
        String nombre = " Matemáticas I    ";
        String descripcion = "Fundamentos";
        Integer creditos = 6;

        // Act
        Curso curso = Curso.crear(nombre, descripcion, creditos);

        // Assert
        assertEquals("Matemáticas I", curso.getNombre());
        assertEquals("Fundamentos", curso.getDescripcion());
        assertEquals(6, curso.getCreditos());
        log.info("Resultado: curso = {}, descripción = {}, créditos = {}",
                curso.getNombre(), curso.getDescripcion(), curso.getCreditos());
    }

    // Verifica que la creación rechace créditos que no sean positivos.
    @Test void crear_creditosNoPositivos_lanzaDatoInvalidoException() {
        // Arrange
        String nombre = "Matemáticas I";
        Integer creditos = 0;

        // Act + Assert: los créditos cero deben ser rechazados.
        assertThrows(DatoInvalidoException.class,
                () -> Curso.crear(nombre, null, creditos));
        log.info("Resultado: creación rechazada por créditos cero");
    }

    // Verifica que la actualización reemplace nombre, descripción y créditos.
    @Test void actualizar_datosValidos_actualizaCampos() {
        // Arrange
        Curso curso = Curso.crear("Matemáticas I", "Fundamentos", 6);

        // Act
        curso.actualizar("Física I", "Mecánica", 8);

        // Assert
        assertEquals("Física I", curso.getNombre());
        assertEquals("Mecánica", curso.getDescripcion());
        assertEquals(8, curso.getCreditos());
        log.info("Resultado: curso actualizado = {}, descripción = {}, créditos = {}",
                curso.getNombre(), curso.getDescripcion(), curso.getCreditos());
    }

    // Verifica que un nombre vacío se rechace durante la actualización.
    @Test void actualizar_nombreVacio_lanzaDatoInvalidoException() {
        // Arrange
        Curso curso = Curso.crear("Matemáticas I", null, 6);

        // Act + Assert: la actualización debe rechazar el nombre vacío.
        assertThrows(DatoInvalidoException.class,
                () -> curso.actualizar(" ", null, 6));
        log.info("Resultado: actualización rechazada por nombre vacío");
    }
}
