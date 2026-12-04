package com.vicente.escuela.services.inscripciones;

import com.vicente.escuela.dto.inscripciones.InscripcionRequest;
import com.vicente.escuela.dto.inscripciones.InscripcionResponse;
import com.vicente.escuela.entities.Alumno;
import com.vicente.escuela.entities.Aula;
import com.vicente.escuela.entities.Curso;
import com.vicente.escuela.entities.Grupo;
import com.vicente.escuela.entities.Inscripcion;
import com.vicente.escuela.entities.Maestro;
import com.vicente.escuela.exceptions.ConflictoException;
import com.vicente.escuela.exceptions.EntidadRelacionadaException;
import com.vicente.escuela.exceptions.RecursoNoEncontradoException;
import com.vicente.escuela.mappers.InscripcionMapper;
import com.vicente.escuela.repositories.AlumnoRepository;
import com.vicente.escuela.repositories.CalificacionRepository;
import com.vicente.escuela.repositories.GrupoRepository;
import com.vicente.escuela.repositories.InscripcionRepository;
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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InscripcionServiceTest {

    private static final Logger log = LoggerFactory.getLogger(InscripcionServiceTest.class);

    @Mock InscripcionRepository inscripciones;
    @Mock AlumnoRepository alumnos;
    @Mock GrupoRepository grupos;
    @Mock CalificacionRepository calificaciones;
    @Mock InscripcionMapper mapper;
    @InjectMocks InscripcionServiceImpl service;

    // Verifica que registrar asocie el alumno con el grupo y guarde la inscripción.
    @Test
    void registrar_datosValidos_registraInscripcion() {
        // Arrange
        InscripcionRequest request = req();
        Alumno alumno = alumno();
        Grupo grupo = grupo(5L);
        Inscripcion inscripcion = Inscripcion.crear(alumno, grupo);
        InscripcionResponse respuesta = response();
        when(alumnos.findById(10L)).thenReturn(Optional.of(alumno));
        when(grupos.findById(5L)).thenReturn(Optional.of(grupo));
        when(mapper.requestAEntidad(request, alumno, grupo)).thenReturn(inscripcion);
        when(mapper.entidadAResponse(inscripcion)).thenReturn(respuesta);

        // Act
        InscripcionResponse resultado = service.registrar(request);

        // Assert
        assertEquals(respuesta, resultado);
        verify(inscripciones).saveAndFlush(inscripcion);
        log.info("Resultado: inscripción registrada para {} en periodo {}",
                alumno.obtenerNombreCompleto(), grupo.getPeriodo());
    }

    // Verifica que no se repita la inscripción del mismo alumno al mismo grupo.
    @Test
    void registrar_alumnoYGrupoDuplicados_lanzaConflictoException() {
        // Arrange
        when(alumnos.findById(10L)).thenReturn(Optional.of(alumno()));
        when(grupos.findById(5L)).thenReturn(Optional.of(grupo(5L)));
        when(inscripciones.existsByAlumnoIdAndGrupoId(10L, 5L)).thenReturn(true);

        // Act + Assert
        assertThrows(ConflictoException.class, () -> service.registrar(req()));
        verify(inscripciones, never()).saveAndFlush(any(Inscripcion.class));
        log.info("Resultado: registro rechazado; el alumno 10 ya está inscrito al grupo 5");
    }

    // Verifica que no se registre una inscripción para un alumno inexistente.
    @Test
    void registrar_alumnoInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        when(alumnos.findById(10L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RecursoNoEncontradoException.class, () -> service.registrar(req()));
        verify(inscripciones, never()).saveAndFlush(any(Inscripcion.class));
        log.info("Resultado: registro rechazado; alumno con ID 10 no encontrado");
    }

    // Verifica que obtenerPorId devuelva la inscripción existente.
    @Test
    void obtenerPorId_inscripcionExistente_retornaInscripcion() {
        // Arrange
        Inscripcion inscripcion = Inscripcion.crear(alumno(), grupo(5L));
        when(inscripciones.findById(1L)).thenReturn(Optional.of(inscripcion));
        when(mapper.entidadAResponse(inscripcion)).thenReturn(response());

        // Act
        InscripcionResponse resultado = service.obtenerPorId(1L);

        // Assert
        assertEquals(response(), resultado);
        log.info("Resultado: inscripción consultada; fecha = {}", resultado.fechaInscripcion());
    }

    // Verifica que listar devuelva las inscripciones encontradas.
    @Test
    void listar_conInscripciones_retornaLista() {
        // Arrange
        Inscripcion inscripcion = Inscripcion.crear(alumno(), grupo(5L));
        when(inscripciones.findAll()).thenReturn(List.of(inscripcion));
        when(mapper.entidadAResponse(inscripcion)).thenReturn(response());

        // Act
        List<InscripcionResponse> resultado = service.listar();

        // Assert
        assertEquals(1, resultado.size());
        log.info("Resultado: listado de inscripciones contiene {} registro(s)", resultado.size());
    }

    // Verifica que listar propague los errores del repositorio.
    @Test
    void listar_errorDeRepositorio_propagaExcepcion() {
        // Arrange
        when(inscripciones.findAll()).thenThrow(new RuntimeException("repositorio"));

        // Act + Assert
        assertThrows(RuntimeException.class, () -> service.listar());
        log.info("Resultado: el error del repositorio se propagó al listar inscripciones");
    }

    // Verifica que obtenerPorId rechace una inscripción inexistente.
    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        when(inscripciones.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RecursoNoEncontradoException.class, () -> service.obtenerPorId(99L));
        log.info("Resultado: consulta rechazada; inscripción con ID 99 no encontrada");
    }

    // Verifica que actualizar rechace una combinación alumno-grupo ya existente.
    @Test
    void actualizar_combinacionYaExistente_lanzaConflictoException() {
        // Arrange
        when(inscripciones.findById(1L))
                .thenReturn(Optional.of(Inscripcion.crear(alumno(), grupo(5L))));
        when(alumnos.findById(10L)).thenReturn(Optional.of(alumno()));
        when(grupos.findById(5L)).thenReturn(Optional.of(grupo(5L)));
        when(inscripciones.existsByAlumnoIdAndGrupoIdAndIdNot(10L, 5L, 1L)).thenReturn(true);

        // Act + Assert
        assertThrows(ConflictoException.class, () -> service.actualizar(req(), 1L));
        verify(inscripciones, never()).saveAndFlush(any(Inscripcion.class));
        log.info("Resultado: actualización rechazada; el alumno 10 ya tiene inscripción al grupo 5");
    }

    // Verifica que actualizar cambie la inscripción a otro grupo válido.
    @Test
    void actualizar_otroGrupoValido_actualizaInscripcion() {
        // Arrange
        Inscripcion inscripcion = Inscripcion.crear(alumno(), grupo(5L));
        Alumno alumnoActualizado = alumno();
        Grupo otroGrupo = grupo(6L);
        InscripcionRequest request = new InscripcionRequest(10L, 6L);
        when(inscripciones.findById(1L)).thenReturn(Optional.of(inscripcion));
        when(alumnos.findById(10L)).thenReturn(Optional.of(alumnoActualizado));
        when(grupos.findById(6L)).thenReturn(Optional.of(otroGrupo));
        when(mapper.entidadAResponse(inscripcion)).thenReturn(response());

        // Act
        service.actualizar(request, 1L);

        // Assert
        assertSame(alumnoActualizado, inscripcion.getAlumno());
        assertSame(otroGrupo, inscripcion.getGrupo());
        verify(inscripciones).saveAndFlush(inscripcion);
        log.info("Resultado: inscripción actualizada para {} al grupo {} del periodo {}",
                alumnoActualizado.obtenerNombreCompleto(), otroGrupo.getId(), otroGrupo.getPeriodo());
    }

    // Verifica que no se elimine una inscripción con calificación asociada.
    @Test
    void eliminar_conCalificacion_lanzaEntidadRelacionadaException() {
        // Arrange
        Inscripcion inscripcion = Inscripcion.crear(alumno(), grupo(5L));
        when(inscripciones.findById(1L)).thenReturn(Optional.of(inscripcion));
        when(calificaciones.existsByInscripcionId(1L)).thenReturn(true);

        // Act + Assert
        assertThrows(EntidadRelacionadaException.class, () -> service.eliminar(1L));
        verify(inscripciones, never()).delete(any(Inscripcion.class));
        log.info("Resultado: eliminación rechazada; la inscripción tiene calificación asociada");
    }

    // Verifica que se elimine una inscripción sin calificación asociada.
    @Test
    void eliminar_sinCalificacion_eliminaInscripcion() {
        // Arrange
        Inscripcion inscripcion = Inscripcion.crear(alumno(), grupo(5L));
        when(inscripciones.findById(1L)).thenReturn(Optional.of(inscripcion));
        when(calificaciones.existsByInscripcionId(1L)).thenReturn(false);

        // Act
        service.eliminar(1L);

        // Assert
        verify(inscripciones).delete(inscripcion);
        log.info("Resultado: inscripción de {} eliminada sin calificación",
                inscripcion.getAlumno().obtenerNombreCompleto());
    }

    // Verifica que eliminar rechace una inscripción inexistente.
    @Test
    void eliminar_idInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        when(inscripciones.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RecursoNoEncontradoException.class, () -> service.eliminar(99L));
        verify(inscripciones, never()).delete(any(Inscripcion.class));
        log.info("Resultado: eliminación rechazada; inscripción con ID 99 no encontrada");
    }


    //-------------------------------------------------------------------
    private InscripcionRequest req() {
        return new InscripcionRequest(10L, 5L);
    }

    private InscripcionResponse response() {
        return new InscripcionResponse(1L, null, null, null, "03/12/2026");
    }

    private Alumno alumno() {
        return Alumno.crear("Carla", "López", "Díaz");
    }


    //-------------------------------------------------------------------
    private Grupo grupo(Long id) {
        return Grupo.builder()
                .id(id)
                .periodo("2026-01")
                .curso(Curso.crear("Matemáticas I", null, 6))
                .maestro(Maestro.crear("Ana", "Pérez", "López", "ana@escuela.com", "5512345678"))
                .aula(Aula.crear("Aula 101", 30))
                .build();
    }
}
