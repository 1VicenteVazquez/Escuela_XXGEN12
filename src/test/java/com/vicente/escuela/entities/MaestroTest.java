package com.vicente.escuela.entities;

import com.vicente.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import static org.junit.jupiter.api.Assertions.*;

class MaestroTest {
    private static final Logger log = LoggerFactory.getLogger(MaestroTest.class);

    // Verifica que la creación recorte los datos y normalice el correo.
    @Test void crear_datosValidos_retornaMaestroConDatosSinEspacios() {
        // Arrange
        String telefono = " 5512345678 ";

        // Act
        Maestro maestro = Maestro.crear(
                " Ana ",
                " Pérez ",
                " López ",
                " ANA@ESCUELA.COM ",
                telefono);

        // Assert
        assertEquals("ana@escuela.com", maestro.getEmail());
        assertEquals("Ana Pérez López", maestro.obtenerNombreCompleto());
        assertEquals("5512345678", maestro.getTelefono());
        log.info("Resultado: maestro = {}, email = {}, teléfono = {}",
                maestro.obtenerNombreCompleto(), maestro.getEmail(), maestro.getTelefono());
    }

    // Verifica que la creación rechace un correo vacío.
    @Test void crear_emailVacio_lanzaDatoInvalidoException() {
        // Arrange
        String email = " ";

        // Act + Assert: el correo vacío debe ser rechazado.
        assertThrows(DatoInvalidoException.class,
                () -> Maestro.crear("Ana",
                        "Pérez",
                        "López",
                        email,
                        "5512345678"));
        log.info("Resultado: creación de maestro rechazada por email vacío");
    }

    // Verifica que la actualización cambie los datos y normalice el correo.
    @Test void actualizar_datosValidos_actualizaCampos() {
        // Arrange
        Maestro maestro = Maestro.crear("Ana",
                "Pérez",
                "López",
                "ana@escuela.com",
                "5512345678");

        // Act
        maestro.actualizar("Luis",
                "Díaz",
                "Ruiz",
                "LUIS@ESCUELA.COM",
                "5587654321");

        // Assert
        assertEquals("Luis Díaz Ruiz", maestro.obtenerNombreCompleto());
        assertEquals("luis@escuela.com", maestro.getEmail());
        assertEquals("5587654321", maestro.getTelefono());
        log.info("Resultado: maestro actualizado = {}, email = {}, teléfono = {}",
                maestro.obtenerNombreCompleto(), maestro.getEmail(), maestro.getTelefono());
    }

    // Verifica que un teléfono inválido se rechace sin modificar al maestro.
    @Test void actualizar_telefonoInvalido_lanzaDatoInvalidoException() {
        // Arrange
        Maestro maestro = Maestro.crear("Ana",
                "Pérez",
                "López",
                "ana@escuela.com",
                "5512345678");

        // Act + Assert: el teléfono de longitud incorrecta debe rechazarse.
        assertThrows(DatoInvalidoException.class,
                () -> maestro.actualizar("Luis",
                        "Díaz",
                        "Ruiz",
                        "luis@escuela.com",
                        "123"));

        // Assert: los datos anteriores se conservan tras el fallo.
        assertEquals("Ana", maestro.getNombre());
        assertEquals("5512345678", maestro.getTelefono());
        log.info("Resultado: actualización rechazada; se conserva maestro {} con teléfono {}",
                maestro.getNombre(), maestro.getTelefono());
    }
}
