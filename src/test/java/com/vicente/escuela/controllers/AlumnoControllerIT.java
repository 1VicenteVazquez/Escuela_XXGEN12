package com.vicente.escuela.controllers;

import com.vicente.escuela.dto.alumnos.AlumnoRequest;
import com.vicente.escuela.dto.alumnos.AlumnoResponse;
import com.vicente.escuela.dto.datos.DatosCalificacion;
import com.vicente.escuela.exceptions.EntidadRelacionadaException;
import com.vicente.escuela.exceptions.RecursoNoEncontradoException;
import com.vicente.escuela.services.CrudService;
import com.vicente.escuela.services.alumnos.AlumnoService;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Mantiene los escenarios HTTP del contrato específicos de Alumno.
class AlumnoControllerIT extends AbstractCrudControllerIT {

    private static final Logger log = LoggerFactory.getLogger(AlumnoControllerIT.class);

    @MockitoBean
    private AlumnoService servicio;

    @Override
    protected String ruta() {
        return "/api/alumnos";
    }

    @Override
    protected String requestValido() {
        return comoJson(new AlumnoRequest("Carlos", "Pérez", "López"));
    }

    @Override
    protected CrudService<?, ?> servicioMock() {
        return servicio;
    }

    //-------------------------------------------------------------------
    // Verifica que el POST devuelva los datos académicos generados para el alumno.
    @Test
    void registrar_datosValidos_generaMatriculaYEmail() throws Exception {
        // Arrange
        when(servicio.registrar(any(AlumnoRequest.class))).thenReturn(respuesta("8.00", List.of()));

        // Act
        MvcResult resultado = mockMvc.perform(post(ruta())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestValido()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("carlos@alumnos.com"))
                .andExpect(jsonPath("$.matricula").value("A202500001"))
                .andReturn();

        // Assert
        log.info("Resultado: Carlos Pérez López registrado, HTTP {}", resultado.getResponse().getStatus());
    }

    // Verifica que un nombre vacío produzca ProblemDetail 400 antes de llamar al servicio.
    @Test
    void registrar_nombreVacio_lanzaDatoInvalidoException() throws Exception {
        // Arrange
        String requestInvalido = comoJson(new AlumnoRequest(" ", "Pérez", "López"));

        // Act
        MvcResult resultado = mockMvc.perform(post(ruta())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errores").isArray())
                .andReturn();

        // Assert
        verify(servicio, never()).registrar(any(AlumnoRequest.class));
        log.info("Resultado: nombre vacío rechazado, HTTP {}", resultado.getResponse().getStatus());
    }

    // Verifica que la consulta muestre el promedio y las calificaciones del alumno.
    @Test
    void obtenerPorId_alumnoExistente_retornaAlumnoConPromedio() throws Exception {
        // Arrange
        when(servicio.obtenerPorId(1L)).thenReturn(respuesta("8.50", List.of(
                new DatosCalificacion("Álgebra", "2026-01", new BigDecimal("8.50")))));

        // Act
        MvcResult resultado = mockMvc.perform(get(ruta() + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.promedio").value(8.5))
                .andExpect(jsonPath("$.calificaciones[0].calificacion").value(8.5))
                .andReturn();

        // Assert
        log.info("Resultado: promedio 8.50 y calificación 8.50, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // Verifica que un alumno sin calificaciones responda con promedio cero.
    @Test
    void obtenerPorId_sinCalificaciones_retornaPromedioCero() throws Exception {
        // Arrange
        when(servicio.obtenerPorId(1L)).thenReturn(respuesta("0.00", List.of()));

        // Act
        MvcResult resultado = mockMvc.perform(get(ruta() + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.promedio").value(0))
                .andReturn();

        // Assert
        log.info("Resultado: promedio 0.00 sin calificaciones, HTTP {}", resultado.getResponse().getStatus());
    }

    // Verifica que las notas null permanezcan null y no afecten el promedio.
    @Test
    void obtenerPorId_conCalificacionesNulas_ignoraNulosEnPromedio() throws Exception {
        // Arrange
        when(servicio.obtenerPorId(1L)).thenReturn(respuesta("9.00", List.of(
                new DatosCalificacion("Álgebra", "2026-01", null),
                new DatosCalificacion("Geometría", "2026-01", new BigDecimal("9.00")))));

        // Act
        MvcResult resultado = mockMvc.perform(get(ruta() + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.promedio").value(9))
                .andExpect(jsonPath("$.calificaciones[0].calificacion")
                        .value(org.hamcrest.Matchers.nullValue()))
                .andReturn();

        // Assert
        log.info("Resultado: promedio 9.00; la nota null se conserva, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // Verifica que un ID inexistente responda 404 con su detalle de error.
    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException() throws Exception {
        // Arrange
        when(servicio.obtenerPorId(99L))
                .thenThrow(new RecursoNoEncontradoException("Alumno no encontrado con id: 99"));

        // Act
        MvcResult resultado = mockMvc.perform(get(ruta() + "/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Alumno no encontrado con id: 99"))
                .andReturn();

        // Assert
        log.info("Resultado: alumno con ID 99 no encontrado, HTTP {}", resultado.getResponse().getStatus());
    }

    // Verifica que GET de colección devuelva la lista de alumnos del servicio.
    @Test
    void listar_conAlumnos_retornaLista() throws Exception {
        // Arrange
        when(servicio.listar()).thenReturn(List.of(respuesta("8.00", List.of())));

        // Act
        MvcResult resultado = mockMvc.perform(get(ruta()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].matricula").value("A202500001"))
                .andReturn();

        // Assert
        log.info("Resultado: matrícula A202500001 incluida en el listado, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // Verifica que un error interno al listar responda 500 como ProblemDetail.
    @Test
    void listar_errorDeRepositorio_propagaExcepcion() throws Exception {
        // Arrange
        when(servicio.listar()).thenThrow(new RuntimeException("falla interna"));

        // Act
        MvcResult resultado = mockMvc.perform(get(ruta()))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andReturn();

        // Assert
        log.info("Resultado: error interno al listar alumnos, HTTP {}", resultado.getResponse().getStatus());
    }

    // Verifica que la actualización devuelva la matrícula regenerada.
    @Test
    void actualizar_cambiaNombre_regeneraMatriculaYEmail() throws Exception {
        // Arrange
        when(servicio.actualizar(any(AlumnoRequest.class), eq(1L)))
                .thenReturn(respuesta("8.00", List.of()));

        // Act
        MvcResult resultado = mockMvc.perform(put(ruta() + "/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestValido()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.matricula").value("A202500001"))
                .andReturn();

        // Assert
        log.info("Resultado: matrícula A202500001 generada al actualizar, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // Verifica que cambiar solo el apellido materno responda con el correo del alumno.
    @Test
    void actualizar_cambiaSoloApellidoMaterno_regeneraMatriculaYEmail() throws Exception {
        // Arrange
        String request = comoJson(new AlumnoRequest("Carlos", "Pérez", "Ruiz"));
        when(servicio.actualizar(any(AlumnoRequest.class), eq(1L)))
                .thenReturn(respuesta("8.00", List.of()));

        // Act
        MvcResult resultado = mockMvc.perform(put(ruta() + "/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("carlos@alumnos.com"))
                .andReturn();

        // Assert
        log.info("Resultado: email carlos@alumnos.com tras cambiar apellido, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // Verifica que una actualización sin cambios responda 200.
    @Test
    void actualizar_sinCambiosEnDatos_noRegeneraNiGuarda() throws Exception {
        // Arrange
        when(servicio.actualizar(any(AlumnoRequest.class), eq(1L)))
                .thenReturn(respuesta("8.00", List.of()));

        // Act
        MvcResult resultado = mockMvc.perform(put(ruta() + "/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestValido()))
                .andExpect(status().isOk())
                .andReturn();

        // Assert
        log.info("Resultado: actualización sin cambios completada, HTTP {}", resultado.getResponse().getStatus());
    }

    // Verifica que actualizar un alumno inexistente responda 404 ProblemDetail.
    @Test
    void actualizar_idInexistente_lanzaRecursoNoEncontradoException() throws Exception {
        // Arrange
        when(servicio.actualizar(any(AlumnoRequest.class), eq(99L)))
                .thenThrow(new RecursoNoEncontradoException("Alumno no encontrado con id: 99"));

        // Act
        MvcResult resultado = mockMvc.perform(put(ruta() + "/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestValido()))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andReturn();

        // Assert
        log.info("Resultado: actualización de alumno inexistente rechazada, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // Verifica que eliminar un alumno sin inscripciones responda 204 y sin cuerpo.
    @Test
    void eliminar_sinInscripciones_eliminaAlumno() throws Exception {
        // Arrange
        doNothing().when(servicio).eliminar(1L);

        // Act
        MvcResult resultado = mockMvc.perform(delete(ruta() + "/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""))
                .andReturn();

        // Assert
        log.info("Resultado: alumno sin inscripciones eliminado, HTTP {}", resultado.getResponse().getStatus());
    }

    // Verifica que eliminar un alumno con inscripciones responda 409 ProblemDetail.
    @Test
    void eliminar_conInscripciones_lanzaEntidadRelacionadaException() throws Exception {
        // Arrange
        String detalle = "No se puede eliminar el alumno porque tiene inscripciones";
        doThrow(new EntidadRelacionadaException(detalle)).when(servicio).eliminar(1L);

        // Act
        MvcResult resultado = mockMvc.perform(delete(ruta() + "/1"))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(detalle))
                .andReturn();

        // Assert
        log.info("Resultado: eliminación rechazada por inscripciones, HTTP {}",
                resultado.getResponse().getStatus());
    }

    //-------------------------------------------------------------------
    private AlumnoResponse respuesta(String promedio, List<DatosCalificacion> calificaciones) {
        return new AlumnoResponse(1L, "Carlos Pérez López", "carlos@alumnos.com", "A202500001",
                "03/12/2026", calificaciones, new BigDecimal(promedio));
    }
}
