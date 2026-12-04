package com.vicente.escuela.services.calificaciones;

import com.vicente.escuela.dto.calificaciones.CalificacionRequest;
import com.vicente.escuela.dto.calificaciones.CalificacionResponse;
import com.vicente.escuela.entities.Alumno;
import com.vicente.escuela.entities.Aula;
import com.vicente.escuela.entities.Calificacion;
import com.vicente.escuela.entities.Curso;
import com.vicente.escuela.entities.Grupo;
import com.vicente.escuela.entities.Inscripcion;
import com.vicente.escuela.entities.Maestro;
import com.vicente.escuela.exceptions.ConflictoException;
import com.vicente.escuela.exceptions.RecursoNoEncontradoException;
import com.vicente.escuela.mappers.CalificacionMapper;
import com.vicente.escuela.repositories.CalificacionRepository;
import com.vicente.escuela.repositories.InscripcionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CalificacionServiceTest {

    private static final Logger log = LoggerFactory.getLogger(CalificacionServiceTest.class);

    @Mock CalificacionRepository calificaciones;
    @Mock CalificacionMapper mapper;
    @Mock InscripcionRepository inscripciones;
    @InjectMocks CalificacionServiceImpl service;

    // Verifica que se registre la calificación y se asocie a la inscripción.
    @Test
    void registrar_datosValidos_registraCalificacion() {
        // Arrange
        CalificacionRequest request = req();
        Inscripcion inscripcion = inscripcion();
        Calificacion calificacion = Calificacion.crear(inscripcion, request.calificacion());
        CalificacionResponse respuesta = response();
        when(inscripciones.findById(15L)).thenReturn(Optional.of(inscripcion));
        when(mapper.requestAEntidad(request, inscripcion)).thenReturn(calificacion);
        when(mapper.entidadAResponse(calificacion)).thenReturn(respuesta);

        // Act
        CalificacionResponse resultado = service.registrar(request);

        // Assert
        assertEquals(respuesta, resultado);
        verify(calificaciones).saveAndFlush(calificacion);
        log.info("Resultado: calificación {} registrada para la inscripción 15", resultado.calificacion());
    }

    // Verifica que no se registre una segunda calificación para la inscripción.
    @Test
    void registrar_inscripcionYaCalificada_lanzaConflictoException() {
        // Arrange
        when(inscripciones.findById(15L)).thenReturn(Optional.of(inscripcion()));
        when(calificaciones.existsByInscripcionId(15L)).thenReturn(true);

        // Act + Assert
        assertThrows(ConflictoException.class, () -> service.registrar(req()));
        verify(calificaciones, never()).saveAndFlush(any(Calificacion.class));
        log.info("Resultado: registro rechazado; la inscripción 15 ya tiene calificación");
    }

    // Verifica que no se registre una calificación para una inscripción inexistente.
    @Test
    void registrar_inscripcionInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        CalificacionRequest request = new CalificacionRequest(99L, new BigDecimal("8.5"));
        when(inscripciones.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RecursoNoEncontradoException.class, () -> service.registrar(request));
        verify(calificaciones, never()).saveAndFlush(any(Calificacion.class));
        log.info("Resultado: registro rechazado; inscripción con ID 99 no encontrada");
    }

    // Verifica que obtenerPorId devuelva la calificación existente.
    @Test
    void obtenerPorId_calificacionExistente_retornaCalificacion() {
        // Arrange
        Calificacion calificacion = Calificacion.crear(inscripcion(), new BigDecimal("8.5"));
        when(calificaciones.findById(1L)).thenReturn(Optional.of(calificacion));
        when(mapper.entidadAResponse(calificacion)).thenReturn(response());

        // Act
        CalificacionResponse resultado = service.obtenerPorId(1L);

        // Assert
        assertEquals(response(), resultado);
        log.info("Resultado: calificación consultada = {}", resultado.calificacion());
    }

    // Verifica que obtenerPorId rechace una calificación inexistente.
    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        when(calificaciones.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RecursoNoEncontradoException.class, () -> service.obtenerPorId(99L));
        log.info("Resultado: consulta rechazada; calificación con ID 99 no encontrada");
    }

    // Verifica que listar devuelva las calificaciones encontradas.
    @Test
    void listar_conCalificaciones_retornaLista() {
        // Arrange
        Calificacion calificacion = Calificacion.crear(inscripcion(), new BigDecimal("8.5"));
        when(calificaciones.findAll()).thenReturn(List.of(calificacion));
        when(mapper.entidadAResponse(calificacion)).thenReturn(response());

        // Act
        List<CalificacionResponse> resultado = service.listar();

        // Assert
        assertEquals(1, resultado.size());
        log.info("Resultado: listado de calificaciones contiene {} registro(s)", resultado.size());
    }

    // Verifica que listar propague los errores del repositorio.
    @Test
    void listar_errorDeRepositorio_propagaExcepcion() {
        // Arrange
        when(calificaciones.findAll()).thenThrow(new RuntimeException("repositorio"));

        // Act + Assert
        assertThrows(RuntimeException.class, () -> service.listar());
        log.info("Resultado: el error del repositorio se propagó al listar calificaciones");
    }

    // Verifica que actualizar cambie la calificación de una inscripción existente.
    @Test
    void actualizar_valorValido_actualizaCalificacion() {
        // Arrange
        Inscripcion inscripcion = inscripcion();
        Calificacion calificacion = Calificacion.crear(inscripcion, new BigDecimal("7.0"));
        CalificacionRequest request = new CalificacionRequest(15L, new BigDecimal("9.0"));
        when(calificaciones.findById(1L)).thenReturn(Optional.of(calificacion));
        when(inscripciones.findById(15L)).thenReturn(Optional.of(inscripcion));
        when(mapper.entidadAResponse(calificacion)).thenReturn(response());

        // Act
        service.actualizar(request, 1L);

        // Assert
        assertEquals(new BigDecimal("9.0"), calificacion.getCalificacion());
        verify(calificaciones).saveAndFlush(calificacion);
        log.info("Resultado: calificación actualizada a {}", calificacion.getCalificacion());
    }

    // Verifica que actualizar rechace una calificación inexistente.
    @Test
    void actualizar_idInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        when(calificaciones.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RecursoNoEncontradoException.class, () -> service.actualizar(req(), 99L));
        verify(calificaciones, never()).saveAndFlush(any(Calificacion.class));
        log.info("Resultado: actualización rechazada; calificación con ID 99 no encontrada");
    }

    // Verifica que no se reasigne una inscripción que ya tiene otra calificación.
    @Test
    void actualizar_inscripcionYaCalificada_lanzaConflicto() {
        // Arrange
        Calificacion calificacion = Calificacion.crear(inscripcion(), new BigDecimal("7.0"));
        when(calificaciones.findById(1L)).thenReturn(Optional.of(calificacion));
        when(inscripciones.findById(15L)).thenReturn(Optional.of(inscripcion()));
        when(calificaciones.existsByInscripcion_IdAndIdNot(15L, 1L)).thenReturn(true);

        // Act + Assert
        assertThrows(ConflictoException.class, () -> service.actualizar(req(), 1L));
        verify(calificaciones, never()).saveAndFlush(any(Calificacion.class));
        log.info("Resultado: actualización rechazada; la inscripción 15 ya está calificada");
    }

    // Verifica que se elimine una calificación existente.
    @Test
    void eliminar_calificacionExistente_eliminaCalificacion() {
        // Arrange
        Calificacion calificacion = Calificacion.crear(inscripcion(), new BigDecimal("8.0"));
        when(calificaciones.findById(1L)).thenReturn(Optional.of(calificacion));

        // Act
        service.eliminar(1L);

        // Assert
        verify(calificaciones).delete(calificacion);
        log.info("Resultado: calificación {} eliminada", calificacion.getCalificacion());
    }

    // Verifica que eliminar rechace una calificación inexistente.
    @Test
    void eliminar_idInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        when(calificaciones.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RecursoNoEncontradoException.class, () -> service.eliminar(99L));
        verify(calificaciones, never()).delete(any(Calificacion.class));
        log.info("Resultado: eliminación rechazada; calificación con ID 99 no encontrada");
    }


    //-------------------------------------------------------------------
    private CalificacionRequest req() {
        return new CalificacionRequest(15L, new BigDecimal("8.5"));
    }

    private CalificacionResponse response() {
        return new CalificacionResponse(1L, null, new BigDecimal("8.5"), "03/12/2026");
    }

    private Inscripcion inscripcion() {
        Alumno alumno = Alumno.crear("Carla", "López", "Díaz");
        Grupo grupo = Grupo.crear("2026-01", Curso.crear("Matemáticas I", null, 6),
                Maestro.crear("Ana", "Pérez", "López", "ana@escuela.com", "5512345678"),
                Aula.crear("Aula 101", 30));
        return Inscripcion.crear(alumno, grupo);
    }
}
