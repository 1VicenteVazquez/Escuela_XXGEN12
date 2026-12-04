package com.vicente.escuela.services.grupos;

import com.vicente.escuela.dto.grupos.GrupoRequest;
import com.vicente.escuela.dto.grupos.GrupoResponse;
import com.vicente.escuela.entities.Aula;
import com.vicente.escuela.entities.Curso;
import com.vicente.escuela.entities.Grupo;
import com.vicente.escuela.entities.Maestro;
import com.vicente.escuela.exceptions.ConflictoException;
import com.vicente.escuela.exceptions.EntidadRelacionadaException;
import com.vicente.escuela.exceptions.RecursoNoEncontradoException;
import com.vicente.escuela.mappers.GrupoMapper;
import com.vicente.escuela.repositories.AulaRepository;
import com.vicente.escuela.repositories.CursoRepository;
import com.vicente.escuela.repositories.GrupoRepository;
import com.vicente.escuela.repositories.HorarioRepository;
import com.vicente.escuela.repositories.InscripcionRepository;
import com.vicente.escuela.repositories.MaestroRepository;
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
class GrupoServiceTest {

    private static final Logger log = LoggerFactory.getLogger(GrupoServiceTest.class);

    @Mock GrupoRepository grupos;
    @Mock CursoRepository cursos;
    @Mock MaestroRepository maestros;
    @Mock AulaRepository aulas;
    @Mock InscripcionRepository inscripciones;
    @Mock HorarioRepository horarios;
    @Mock GrupoMapper mapper;
    @InjectMocks GrupoServiceImpl service;

    // Verifica que el servicio resuelva las relaciones y registre el grupo.
    @Test
    void registrar_datosValidos_registraGrupo() {
        // Arrange
        GrupoRequest request = req("2026-01");
        Curso curso = curso();
        Maestro maestro = maestro();
        Aula aula = aula();
        Grupo grupo = Grupo.crear("2026-01", curso, maestro, aula);
        prepararRelaciones(curso, maestro, aula);
        when(mapper.requestAEntidad(request, curso, maestro, aula)).thenReturn(grupo);
        when(mapper.entidadAResponse(grupo)).thenReturn(resp());

        // Act
        GrupoResponse resultado = service.registrar(request);

        // Assert
        assertEquals(resp(), resultado);
        verify(grupos).saveAndFlush(grupo);
        log.info("Resultado: grupo registrado para curso {}, maestro {}, aula {} y periodo {}",
                curso.getNombre(), maestro.obtenerNombreCompleto(), aula.getNombre(), grupo.getPeriodo());
    }

    // Verifica que se registre un grupo con periodo en formato yyyy-MM.
    @Test
    void registrar_periodoFormatoValido_registraGrupo() {
        // Arrange
        GrupoRequest request = req("2026-01");
        Curso curso = curso();
        Maestro maestro = maestro();
        Aula aula = aula();
        Grupo grupo = Grupo.crear("2026-01", curso, maestro, aula);
        prepararRelaciones(curso, maestro, aula);
        when(mapper.requestAEntidad(request, curso, maestro, aula)).thenReturn(grupo);
        when(mapper.entidadAResponse(grupo)).thenReturn(resp());

        // Act
        GrupoResponse resultado = service.registrar(request);

        // Assert
        assertEquals("2026-01", grupo.getPeriodo());
        assertEquals("2026-01", resultado.periodo());
        verify(grupos).saveAndFlush(grupo);
        log.info("Resultado: grupo registrado con periodo válido {}", resultado.periodo());
    }

    // Verifica que no se repita la combinación curso-maestro-aula-periodo.
    @Test
    void registrar_combinacionDuplicada_lanzaConflictoException() {
        // Arrange
        prepararRelaciones(curso(), maestro(), aula());
        when(grupos.existsByCurso_IdAndMaestro_IdAndAula_IdAndPeriodo(2L, 7L, 3L, "2026-01"))
                .thenReturn(true);

        // Act + Assert
        assertThrows(ConflictoException.class, () -> service.registrar(req("2026-01")));
        verify(grupos, never()).saveAndFlush(any(Grupo.class));
        log.info("Resultado: registro rechazado; la combinación de relaciones y periodo ya existe");
    }

    // Verifica que no se registre un grupo cuando el curso no existe.
    @Test
    void registrar_cursoInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        when(cursos.findById(2L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RecursoNoEncontradoException.class,
                () -> service.registrar(req("2026-01")));
        verify(grupos, never()).saveAndFlush(any(Grupo.class));
        log.info("Resultado: registro rechazado; curso con ID 2 no encontrado");
    }

    // Verifica que obtenerPorId devuelva el grupo existente.
    @Test
    void obtenerPorId_grupoExistente_retornaGrupoConHorarios() {
        // Arrange
        Grupo grupo = grupo();
        when(grupos.findById(1L)).thenReturn(Optional.of(grupo));
        when(mapper.entidadAResponse(grupo)).thenReturn(resp());

        // Act
        GrupoResponse resultado = service.obtenerPorId(1L);

        // Assert
        assertEquals(resp(), resultado);
        log.info("Resultado: grupo consultado con periodo {}", resultado.periodo());
    }

    // Verifica que listar devuelva los grupos encontrados.
    @Test
    void listar_conGrupos_retornaLista() {
        // Arrange
        Grupo grupo = grupo();
        when(grupos.findAll()).thenReturn(List.of(grupo));
        when(mapper.entidadAResponse(grupo)).thenReturn(resp());

        // Act
        List<GrupoResponse> resultado = service.listar();

        // Assert
        assertEquals(1, resultado.size());
        log.info("Resultado: listado de grupos contiene {} registro(s)", resultado.size());
    }

    // Verifica que listar propague un error del repositorio.
    @Test
    void listar_errorDeRepositorio_propagaExcepcion() {
        // Arrange
        when(grupos.findAll()).thenThrow(new RuntimeException("repositorio"));

        // Act + Assert
        assertThrows(RuntimeException.class, () -> service.listar());
        log.info("Resultado: el error del repositorio se propagó al listar grupos");
    }

    // Verifica que obtenerPorId rechace un grupo inexistente.
    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        when(grupos.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RecursoNoEncontradoException.class, () -> service.obtenerPorId(99L));
        log.info("Resultado: consulta rechazada; grupo con ID 99 no encontrado");
    }

    // Verifica que actualizar cambie el periodo del grupo existente.
    @Test
    void actualizar_datosValidos_actualizaGrupo() {
        // Arrange
        Grupo grupo = grupo();
        prepararRelaciones(curso(), maestro(), aula());
        when(grupos.findById(1L)).thenReturn(Optional.of(grupo));
        when(mapper.entidadAResponse(grupo)).thenReturn(resp());

        // Act
        service.actualizar(req("2026-02"), 1L);

        // Assert
        assertEquals("2026-02", grupo.getPeriodo());
        verify(grupos).saveAndFlush(grupo);
        log.info("Resultado: grupo actualizado al periodo {}", grupo.getPeriodo());
    }

    // Verifica que actualizar rechace una combinación que ya usa otro grupo.
    @Test
    void actualizar_combinacionDeOtroGrupo_lanzaConflictoException() {
        // Arrange
        prepararRelaciones(curso(), maestro(), aula());
        when(grupos.findById(1L)).thenReturn(Optional.of(grupo()));
        when(grupos.existsByCurso_IdAndMaestro_IdAndAula_IdAndPeriodoAndIdNot(
                2L, 7L, 3L, "2026-02", 1L)).thenReturn(true);

        // Act + Assert
        assertThrows(ConflictoException.class,
                () -> service.actualizar(req("2026-02"), 1L));
        verify(grupos, never()).saveAndFlush(any(Grupo.class));
        log.info("Resultado: actualización rechazada; la combinación ya pertenece a otro grupo");
    }

    // Verifica que un grupo con inscripciones asociadas no se elimine.
    @Test
    void eliminar_conInscripciones_lanzaEntidadRelacionadaException() {
        // Arrange
        when(grupos.findById(1L)).thenReturn(Optional.of(grupo()));
        when(inscripciones.existsByGrupo_Id(1L)).thenReturn(true);

        // Act + Assert
        assertThrows(EntidadRelacionadaException.class, () -> service.eliminar(1L));
        verify(grupos, never()).delete(any(Grupo.class));
        log.info("Resultado: eliminación rechazada; el grupo tiene inscripciones");
    }

    // Verifica que un grupo con horarios asociados no se elimine.
    @Test
    void eliminar_conHorarios_lanzaEntidadRelacionadaException() {
        // Arrange
        when(grupos.findById(1L)).thenReturn(Optional.of(grupo()));
        when(inscripciones.existsByGrupo_Id(1L)).thenReturn(false);
        when(horarios.existsByGrupo_Id(1L)).thenReturn(true);

        // Act + Assert
        assertThrows(EntidadRelacionadaException.class, () -> service.eliminar(1L));
        verify(grupos, never()).delete(any(Grupo.class));
        log.info("Resultado: eliminación rechazada; el grupo tiene horarios");
    }

    // Verifica que se elimine un grupo sin inscripciones ni horarios.
    @Test
    void eliminar_sinInscripcionesNiHorarios_eliminaGrupo() {
        // Arrange
        Grupo grupo = grupo();
        when(grupos.findById(1L)).thenReturn(Optional.of(grupo));
        when(inscripciones.existsByGrupo_Id(1L)).thenReturn(false);
        when(horarios.existsByGrupo_Id(1L)).thenReturn(false);

        // Act
        service.eliminar(1L);

        // Assert
        verify(grupos).delete(grupo);
        log.info("Resultado: grupo del periodo {} eliminado sin relaciones hijas", grupo.getPeriodo());
    }


    //-------------------------------------------------------------------
    private void prepararRelaciones(Curso curso, Maestro maestro, Aula aula) {
        when(cursos.findById(2L)).thenReturn(Optional.of(curso));
        when(maestros.findById(7L)).thenReturn(Optional.of(maestro));
        when(aulas.findById(3L)).thenReturn(Optional.of(aula));
    }


    //-------------------------------------------------------------------
    private GrupoRequest req(String periodo) {
        return new GrupoRequest(2L, 7L, 3L, periodo);
    }

    private Curso curso() {
        return Curso.crear("Matemáticas I", null, 6);
    }

    private Maestro maestro() {
        return Maestro.crear("Ana", "Pérez", "López", "ana@escuela.com", "5512345678");
    }

    private Aula aula() {
        return Aula.crear("Aula 101", 30);
    }

    private Grupo grupo() {
        return Grupo.crear("2026-01", curso(), maestro(), aula());
    }

    private GrupoResponse resp() {
        return new GrupoResponse(1L, null, null, null, List.of(), "2026-01");
    }
}
