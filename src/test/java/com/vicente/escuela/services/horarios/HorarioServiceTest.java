package com.vicente.escuela.services.horarios;

import com.vicente.escuela.dto.horarios.HorarioRequest;
import com.vicente.escuela.dto.horarios.HorarioResponse;
import com.vicente.escuela.entities.Aula;
import com.vicente.escuela.entities.Curso;
import com.vicente.escuela.entities.Grupo;
import com.vicente.escuela.entities.Horario;
import com.vicente.escuela.entities.Maestro;
import com.vicente.escuela.enums.DiaSemana;
import com.vicente.escuela.exceptions.ConflictoException;
import com.vicente.escuela.exceptions.DatoInvalidoException;
import com.vicente.escuela.exceptions.RecursoNoEncontradoException;
import com.vicente.escuela.mappers.HorarioMapper;
import com.vicente.escuela.repositories.GrupoRepository;
import com.vicente.escuela.repositories.HorarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HorarioServiceTest {

    private static final Logger log = LoggerFactory.getLogger(HorarioServiceTest.class);

    @Mock HorarioRepository horarios;
    @Mock GrupoRepository grupos;
    @Mock HorarioMapper mapper;
    @InjectMocks HorarioServiceImpl service;

    // Verifica que se registre un horario válido sin traslapes.
    @Test
    void registrar_datosValidos_registraHorario() {
        // Arrange
        Grupo grupo = grupo("2026-01", 1L);
        HorarioRequest request = req(1L, "08:00", "10:00");
        Horario horario = Horario.crear(grupo, DiaSemana.LUNES, "08:00", "10:00");
        when(grupos.findById(1L)).thenReturn(Optional.of(grupo));
        when(mapper.requestAEntidad(request, grupo, DiaSemana.LUNES)).thenReturn(horario);
        stubSinTraslapes(1L, "2026-01", DiaSemana.LUNES, "08:00", "10:00", null);
        when(mapper.entidadAResponse(horario)).thenReturn(response("Lunes 08:00 - 10:00"));

        // Act
        HorarioResponse resultado = service.registrar(request);

        // Assert
        assertEquals("Lunes 08:00 - 10:00", resultado.horario());
        verify(horarios).saveAndFlush(horario);
        log.info("Resultado: horario registrado = {}", resultado.horario());
    }

    // Verifica que la entidad rechace la hora inicial posterior a la hora final.
    @Test
    void registrar_horaInicioMayorAHoraFin_lanzaDatoInvalidoException() {
        // Arrange
        Grupo grupo = grupo("2026-01", 1L);
        HorarioRequest request = req(1L, "10:00", "08:00");
        when(grupos.findById(1L)).thenReturn(Optional.of(grupo));
        when(mapper.requestAEntidad(request, grupo, DiaSemana.LUNES))
                .thenAnswer(invocacion -> Horario.crear(grupo, DiaSemana.LUNES, "10:00", "08:00"));

        // Act + Assert
        assertThrows(DatoInvalidoException.class, () -> service.registrar(request));
        verify(horarios, never()).saveAndFlush(any(Horario.class));
        log.info("Resultado: registro rechazado; la hora inicial 10:00 es posterior a 08:00");
    }

    // Verifica que se rechace un horario con horas de inicio y fin iguales.
    @Test
    void registrar_horaInicioIgualAHoraFin_lanzaDatoInvalidoException() {
        // Arrange
        Grupo grupo = grupo("2026-01", 1L);
        HorarioRequest request = req(1L, "08:00", "08:00");
        when(grupos.findById(1L)).thenReturn(Optional.of(grupo));
        when(mapper.requestAEntidad(request, grupo, DiaSemana.LUNES))
                .thenAnswer(invocacion -> Horario.crear(grupo, DiaSemana.LUNES, "08:00", "08:00"));

        // Act + Assert
        assertThrows(DatoInvalidoException.class, () -> service.registrar(request));
        verify(horarios, never()).saveAndFlush(any(Horario.class));
        log.info("Resultado: registro rechazado; hora de inicio y fin iguales a 08:00");
    }

    // Verifica que un aula ocupada en el mismo periodo cause conflicto.
    @Test
    void registrar_aulaOcupadaPorOtroGrupo_lanzaConflictoException() {
        // Arrange
        Grupo grupo = grupo("2026-01", 1L);
        HorarioRequest request = req(1L, "08:00", "10:00");
        Horario horario = Horario.crear(grupo, DiaSemana.LUNES, "08:00", "10:00");
        when(grupos.findById(1L)).thenReturn(Optional.of(grupo));
        when(mapper.requestAEntidad(request, grupo, DiaSemana.LUNES)).thenReturn(horario);
        when(horarios.existeTraslapeEnGrupo(1L, DiaSemana.LUNES, "08:00", "10:00", null))
                .thenReturn(false);
        when(horarios.existeTraslapeEnAula(3L, "2026-01", 1L, DiaSemana.LUNES,
                "08:00", "10:00", null)).thenReturn(true);

        // Act + Assert
        assertThrows(ConflictoException.class, () -> service.registrar(request));
        verify(horarios, never()).saveAndFlush(any(Horario.class));
        log.info("Resultado: registro rechazado; el aula está ocupada el lunes de 08:00 a 10:00");
    }

    // Verifica que dos horarios del mismo grupo no se traslapen.
    @Test
    void registrar_traslapeEnElMismoGrupo_lanzaConflictoException() {
        // Arrange
        Grupo grupo = grupo("2026-01", 1L);
        HorarioRequest request = req(1L, "08:00", "10:00");
        Horario horario = Horario.crear(grupo, DiaSemana.LUNES, "08:00", "10:00");
        when(grupos.findById(1L)).thenReturn(Optional.of(grupo));
        when(mapper.requestAEntidad(request, grupo, DiaSemana.LUNES)).thenReturn(horario);
        when(horarios.existeTraslapeEnGrupo(1L, DiaSemana.LUNES, "08:00", "10:00", null))
                .thenReturn(true);

        // Act + Assert
        assertThrows(ConflictoException.class, () -> service.registrar(request));
        verify(horarios, never()).saveAndFlush(any(Horario.class));
        log.info("Resultado: registro rechazado por traslape dentro del mismo grupo");
    }

    // Verifica que no se registre un horario para un grupo inexistente.
    @Test
    void registrar_grupoInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        when(grupos.findById(88L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RecursoNoEncontradoException.class,
                () -> service.registrar(req(88L, "08:00", "10:00")));
        verify(horarios, never()).saveAndFlush(any(Horario.class));
        log.info("Resultado: registro rechazado; grupo con ID 88 no encontrado");
    }

    // Verifica que el mismo horario pueda registrarse en un periodo diferente.
    @Test
    void registrar_mismoGrupoDatosIgualesExceptoPeriodo_registraExitosamente() {
        // Arrange
        Grupo grupoFebrero = grupo("2026-02", 2L);
        HorarioRequest request = req(2L, "08:00", "10:00");
        Horario horario = Horario.crear(grupoFebrero, DiaSemana.LUNES, "08:00", "10:00");
        when(grupos.findById(2L)).thenReturn(Optional.of(grupoFebrero));
        when(mapper.requestAEntidad(request, grupoFebrero, DiaSemana.LUNES)).thenReturn(horario);
        stubSinTraslapes(2L, "2026-02", DiaSemana.LUNES, "08:00", "10:00", null);
        when(mapper.entidadAResponse(horario)).thenReturn(response("Lunes 08:00 - 10:00"));

        // Act
        HorarioResponse resultado = service.registrar(request);

        // Assert
        assertEquals("Lunes 08:00 - 10:00", resultado.horario());
        verify(horarios).saveAndFlush(horario);
        log.info("Resultado: horario registrado en periodo {} sin conflicto", grupoFebrero.getPeriodo());
    }

    // Verifica que listar devuelva los horarios encontrados.
    @Test
    void listar_conHorarios_retornaLista() {
        // Arrange
        Horario horario = Horario.crear(grupo("2026-01", 1L), DiaSemana.LUNES, "08:00", "10:00");
        when(horarios.findAll()).thenReturn(List.of(horario));
        when(mapper.entidadAResponse(horario)).thenReturn(response("Lunes 08:00 - 10:00"));

        // Act
        List<HorarioResponse> resultado = service.listar();

        // Assert
        assertEquals(1, resultado.size());
        log.info("Resultado: listado de horarios contiene {} registro(s)", resultado.size());
    }

    // Verifica que listar propague los errores del repositorio.
    @Test
    void listar_errorDeRepositorio_propagaExcepcion() {
        // Arrange
        when(horarios.findAll()).thenThrow(new RuntimeException("repositorio"));

        // Act + Assert
        assertThrows(RuntimeException.class, () -> service.listar());
        log.info("Resultado: el error del repositorio se propagó al listar horarios");
    }

    // Verifica que obtenerPorId rechace un horario inexistente.
    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        when(horarios.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RecursoNoEncontradoException.class, () -> service.obtenerPorId(99L));
        log.info("Resultado: consulta rechazada; horario con ID 99 no encontrado");
    }

    // Verifica que obtenerPorId devuelva el horario existente.
    @Test
    void obtenerPorId_horarioExistente_retornaHorario() {
        // Arrange
        Horario horario = Horario.crear(grupo("2026-01", 1L), DiaSemana.LUNES, "08:00", "10:00");
        when(horarios.findById(1L)).thenReturn(Optional.of(horario));
        when(mapper.entidadAResponse(horario)).thenReturn(response("Lunes 08:00 - 10:00"));

        // Act
        HorarioResponse resultado = service.obtenerPorId(1L);

        // Assert
        assertEquals("Lunes 08:00 - 10:00", resultado.horario());
        log.info("Resultado: horario consultado = {}", resultado.horario());
    }

    // Verifica que actualizar excluya el horario actual al comprobar traslapes.
    @Test
    void actualizar_datosValidos_actualizaHorario() {
        // Arrange
        Grupo grupo = grupo("2026-01", 1L);
        Horario existente = Horario.crear(grupo, DiaSemana.LUNES, "08:00", "10:00");
        Horario propuesta = Horario.crear(grupo, DiaSemana.MIERCOLES, "11:00", "12:00");
        HorarioRequest request = new HorarioRequest(1L, "Miércoles", "11:00", "12:00");
        when(horarios.findById(1L)).thenReturn(Optional.of(existente));
        when(grupos.findById(1L)).thenReturn(Optional.of(grupo));
        when(mapper.requestAEntidad(request, grupo, DiaSemana.MIERCOLES)).thenReturn(propuesta);
        stubSinTraslapes(1L, "2026-01", DiaSemana.MIERCOLES, "11:00", "12:00", 1L);
        when(mapper.entidadAResponse(existente)).thenReturn(response("Miércoles 11:00 - 12:00"));

        // Act
        service.actualizar(request, 1L);

        // Assert
        verify(horarios).saveAndFlush(existente);
        log.info("Resultado: horario actualizado a Miércoles 11:00 - 12:00");
    }

    // Verifica que actualizar rechace una hora inicial posterior a la hora final.
    @Test
    void actualizar_horaInicioMayorAHoraFin_lanzaDatoInvalidoException() {
        // Arrange
        Grupo grupo = grupo("2026-01", 1L);
        Horario existente = Horario.crear(grupo, DiaSemana.LUNES, "08:00", "10:00");
        HorarioRequest request = req(1L, "10:00", "08:00");
        when(horarios.findById(1L)).thenReturn(Optional.of(existente));
        when(grupos.findById(1L)).thenReturn(Optional.of(grupo));
        when(mapper.requestAEntidad(request, grupo, DiaSemana.LUNES))
                .thenAnswer(invocacion -> Horario.crear(grupo, DiaSemana.LUNES, "10:00", "08:00"));

        // Act + Assert
        assertThrows(DatoInvalidoException.class, () -> service.actualizar(request, 1L));
        verify(horarios, never()).saveAndFlush(any(Horario.class));
        log.info("Resultado: actualización rechazada; la hora inicial 10:00 es posterior a 08:00");
    }

    // Verifica que actualizar rechace un aula ocupada por otro grupo en el mismo periodo.
    @Test
    void actualizar_aulaOcupadaPorOtroGrupo_lanzaConflictoException() {
        // Arrange
        Grupo grupoActual = grupo("2026-01", 1L);
        Grupo otroGrupo = grupo("2026-01", 2L);
        Horario existente = Horario.crear(grupoActual, DiaSemana.LUNES, "08:00", "10:00");
        Horario propuesta = Horario.crear(otroGrupo, DiaSemana.LUNES, "08:00", "10:00");
        HorarioRequest request = req(2L, "08:00", "10:00");
        when(horarios.findById(1L)).thenReturn(Optional.of(existente));
        when(grupos.findById(2L)).thenReturn(Optional.of(otroGrupo));
        when(mapper.requestAEntidad(request, otroGrupo, DiaSemana.LUNES)).thenReturn(propuesta);
        when(horarios.existeTraslapeEnGrupo(2L, DiaSemana.LUNES, "08:00", "10:00", 1L))
                .thenReturn(false);
        when(horarios.existeTraslapeEnAula(3L, "2026-01", 2L, DiaSemana.LUNES,
                "08:00", "10:00", 1L)).thenReturn(true);

        // Act + Assert
        assertThrows(ConflictoException.class, () -> service.actualizar(request, 1L));
        verify(horarios, never()).saveAndFlush(any(Horario.class));
        log.info("Resultado: actualización rechazada; otro grupo ocupa el aula en ese periodo");
    }

    // Verifica que un horario pueda moverse a otro periodo sin generar conflicto.
    @Test
    void actualizar_mismoGrupoDatosIgualesExceptoPeriodo_actualizaExitosamente() {
        // Arrange
        Grupo grupoEnero = grupo("2026-01", 1L);
        Grupo grupoFebrero = grupo("2026-02", 2L);
        Horario existente = Horario.crear(grupoEnero, DiaSemana.LUNES, "08:00", "10:00");
        Horario propuesta = Horario.crear(grupoFebrero, DiaSemana.LUNES, "08:00", "10:00");
        HorarioRequest request = req(2L, "08:00", "10:00");
        when(horarios.findById(1L)).thenReturn(Optional.of(existente));
        when(grupos.findById(2L)).thenReturn(Optional.of(grupoFebrero));
        when(mapper.requestAEntidad(request, grupoFebrero, DiaSemana.LUNES)).thenReturn(propuesta);
        stubSinTraslapes(2L, "2026-02", DiaSemana.LUNES, "08:00", "10:00", 1L);
        when(mapper.entidadAResponse(existente)).thenReturn(response("Lunes 08:00 - 10:00"));

        // Act
        service.actualizar(request, 1L);

        // Assert
        assertEquals("2026-02", existente.getGrupo().getPeriodo());
        verify(horarios).saveAndFlush(existente);
        log.info("Resultado: horario actualizado al periodo {} sin conflicto", existente.getGrupo().getPeriodo());
    }

    // Verifica que actualizar rechace un horario inexistente.
    @Test
    void actualizar_idInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        when(horarios.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RecursoNoEncontradoException.class,
                () -> service.actualizar(req(1L, "08:00", "10:00"), 99L));
        verify(horarios, never()).saveAndFlush(any(Horario.class));
        log.info("Resultado: actualización rechazada; horario con ID 99 no encontrado");
    }

    // Verifica que se elimine un horario existente.
    @Test
    void eliminar_horarioExistente_eliminaHorario() {
        // Arrange
        Horario horario = Horario.crear(grupo("2026-01", 1L), DiaSemana.LUNES, "08:00", "10:00");
        when(horarios.findById(1L)).thenReturn(Optional.of(horario));

        // Act
        service.eliminar(1L);

        // Assert
        verify(horarios).delete(horario);
        log.info("Resultado: horario {} eliminado", horario.descripcionHorario());
    }

    // Verifica que eliminar rechace un horario inexistente.
    @Test
    void eliminar_idInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        when(horarios.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RecursoNoEncontradoException.class, () -> service.eliminar(99L));
        verify(horarios, never()).delete(any(Horario.class));
        log.info("Resultado: eliminación rechazada; horario con ID 99 no encontrado");
    }


    //-------------------------------------------------------------------
    private void stubSinTraslapes(Long idGrupo, String periodo, DiaSemana dia,
                                  String horaInicio, String horaFin, Long idHorario) {
        when(horarios.existeTraslapeEnGrupo(idGrupo, dia, horaInicio, horaFin, idHorario))
                .thenReturn(false);
        when(horarios.existeTraslapeEnAula(3L, periodo, idGrupo, dia,
                horaInicio, horaFin, idHorario)).thenReturn(false);
    }

    //-------------------------------------------------------------------
    private HorarioRequest req(Long idGrupo, String horaInicio, String horaFin) {
        return new HorarioRequest(idGrupo, "Lunes", horaInicio, horaFin);
    }


    //-------------------------------------------------------------------
    private HorarioResponse response(String horario) {
        return new HorarioResponse(1L, null, horario);
    }

    private Grupo grupo(String periodo, Long id) {
        return Grupo.builder()
                .id(id)
                .periodo(periodo)
                .curso(Curso.crear("Matemáticas I", null, 6))
                .maestro(Maestro.crear("Ana", "Pérez", "López", "ana@escuela.com", "5512345678"))
                .aula(Aula.builder().id(3L).nombre("Aula 101").capacidad(30).build())
                .build();
    }
}
