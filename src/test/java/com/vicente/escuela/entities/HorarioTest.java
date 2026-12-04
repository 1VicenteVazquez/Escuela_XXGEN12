package com.vicente.escuela.entities;

import com.vicente.escuela.enums.DiaSemana;
import com.vicente.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import static org.junit.jupiter.api.Assertions.*;

class HorarioTest {
    private static final Logger log = LoggerFactory.getLogger(HorarioTest.class);

    // Verifica que un horario válido se cree y genere su descripción.
    @Test void crear_horaInicioMenorQueHoraFin_retornaHorario() {
        // Arrange
        Grupo grupo = grupo();

        // Act
        Horario horario = Horario.crear(grupo, DiaSemana.LUNES, "08:00", "10:00");

        // Assert
        assertSame(grupo, horario.getGrupo());
        assertEquals("Lunes 08:00 - 10:00", horario.descripcionHorario());
        log.info("Resultado: horario creado = {}", horario.descripcionHorario());
    }

    // Verifica que el horario rechace una hora final igual a la hora inicial.
    @Test void crear_horaInicioMayorOIgualQueHoraFin_lanzaDatoInvalidoException() {
        // Arrange
        Grupo grupo = grupo();

        // Act + Assert: la hora final debe ser posterior a la inicial.
        assertThrows(DatoInvalidoException.class,
                () -> Horario.crear(grupo, DiaSemana.LUNES, "10:00", "10:00"));
        log.info("Resultado: creación de horario rechazada porque la hora final no es posterior");
    }

    // Verifica que la actualización reemplace grupo, día y rango horario.
    @Test void actualizar_rangoValido_actualizaHorario() {
        // Arrange
        Horario horario = Horario.crear(grupo(), DiaSemana.LUNES, "08:00", "10:00");
        Grupo grupoActualizado = grupo();

        // Act
        horario.actualizar(grupoActualizado, DiaSemana.MIERCOLES, "11:00", "12:00");

        // Assert
        assertSame(grupoActualizado, horario.getGrupo());
        assertEquals(DiaSemana.MIERCOLES, horario.getDia());
        assertEquals("Miércoles 11:00 - 12:00", horario.descripcionHorario());
        log.info("Resultado: horario actualizado = {}", horario.descripcionHorario());
    }

    // Verifica que un rango invertido se rechace y conserve la hora inicial previa.
    @Test void actualizar_horaInicioMayorAHoraFin_lanzaDatoInvalidoException() {
        // Arrange
        Horario horario = Horario.crear(grupo(), DiaSemana.LUNES, "08:00", "10:00");

        // Act + Assert: una hora inicial posterior a la final debe rechazarse.
        assertThrows(DatoInvalidoException.class,
                () -> horario.actualizar(grupo(), DiaSemana.LUNES, "12:00", "11:00"));

        // Assert: la entidad conserva sus datos previos tras el fallo.
        assertEquals("08:00", horario.getHoraInicio());
        log.info("Resultado: actualización rechazada; se conserva hora de inicio {}", horario.getHoraInicio());
    }


    //-------------------------------------------------------------------
    private Grupo grupo() {
        return Grupo.crear("2026-01", Curso.crear("Matemáticas I", null, 6),
                Maestro.crear("Ana", "Pérez", "López", "ana@escuela.com", "5512345678"),
                Aula.crear("Aula 101", 30));
    }
}
