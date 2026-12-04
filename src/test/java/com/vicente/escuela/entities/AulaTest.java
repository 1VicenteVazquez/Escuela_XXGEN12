package com.vicente.escuela.entities;

import com.vicente.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.junit.jupiter.api.Assertions.*;

class AulaTest {
    private static final Logger log = LoggerFactory.getLogger(AulaTest.class);

    // Verifica que la creación recorte el nombre y conserve la capacidad.
    @Test void crear_datosValidos_retornaAula() {
        // Arrange
        String nombre = " Aula 101 ";
        Integer capacidad = 30;

        // Act
        Aula aula = Aula.crear(nombre, capacidad);

        // Assert
        assertEquals("Aula 101", aula.getNombre());
        assertEquals(30, aula.getCapacidad());
        log.info("Resultado: aula = {}, capacidad = {}", aula.getNombre(), aula.getCapacidad());
    }

    // Verifica que la creación rechace una capacidad que no sea positiva.
    @Test void crear_capacidadNoPositiva_lanzaDatoInvalidoException() {
        // Arrange
        String nombre = "Aula 101";
        Integer capacidad = 0;

        // Act + Assert: la capacidad cero debe ser rechazada.
        assertThrows(DatoInvalidoException.class, () -> Aula.crear(nombre, capacidad));
        log.info("Resultado: creación rechazada por capacidad cero");
    }

    // Verifica que la actualización reemplace el nombre y la capacidad.
    @Test void actualizar_datosValidos_actualizaCampos() {
        // Arrange
        Aula aula = Aula.crear("Aula 101", 30);

        // Act
        aula.actualizar("Laboratorio", 25);

        // Assert
        assertEquals("Laboratorio", aula.getNombre());
        assertEquals(25, aula.getCapacidad());
        log.info("Resultado: aula actualizada = {}, capacidad = {}", aula.getNombre(), aula.getCapacidad());
    }

    // Verifica que un nombre vacío se rechace y no altere el aula existente.
    @Test void actualizar_nombreVacio_lanzaDatoInvalidoException() {
        // Arrange
        Aula aula = Aula.crear("Aula 101", 30);

        // Act + Assert: el nombre vacío debe rechazarse.
        assertThrows(DatoInvalidoException.class, () -> aula.actualizar(" ", 25));

        // Assert: la entidad conserva el nombre previo tras el fallo.
        assertEquals("Aula 101", aula.getNombre());
        log.info("Resultado: actualización rechazada; se conserva el aula {}", aula.getNombre());
    }
}
