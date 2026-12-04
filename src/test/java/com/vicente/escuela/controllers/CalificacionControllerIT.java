package com.vicente.escuela.controllers;

import com.vicente.escuela.dto.calificaciones.CalificacionRequest;
import com.vicente.escuela.dto.calificaciones.CalificacionResponse;
import com.vicente.escuela.dto.datos.DatosAlumno;
import com.vicente.escuela.dto.datos.DatosGrupo;
import com.vicente.escuela.dto.datos.DatosInscripcion;
import com.vicente.escuela.exceptions.ConflictoException;
import com.vicente.escuela.exceptions.RecursoNoEncontradoException;
import com.vicente.escuela.services.CrudService;
import com.vicente.escuela.services.calificaciones.CalificacionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Valida el CRUD HTTP de calificaciones y la regla de una por inscripción.
class CalificacionControllerIT extends AbstractCrudControllerIT {

    private static final Logger log = LoggerFactory.getLogger(CalificacionControllerIT.class);

    @MockitoBean
    private CalificacionService servicio;

    @Override
    protected String ruta() {
        return "/api/calificaciones";
    }

    @Override
    protected String requestValido() {
        return comoJson(new CalificacionRequest(15L, new BigDecimal("8.5")));
    }

    @Override
    protected String requestConIdNulo() {
        return comoJson(new CalificacionRequest(null, new BigDecimal("8.5")));
    }

    @Override
    protected CrudService<?, ?> servicioMock() {
        return servicio;
    }

    // Registrar una calificación devuelve sus datos y la inscripción relacionada.
    @Test
    void registrar_datosValidos_retornaCalificacion() throws Exception {
        // Arrange
        when(servicio.registrar(any(CalificacionRequest.class))).thenReturn(respuesta());

        // Act + Assert
        MvcResult resultado = mockMvc.perform(post(ruta())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestValido()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.inscripcion.alumno.nombre").value("María Gómez Ramos"))
                .andExpect(jsonPath("$.inscripcion.grupo.curso").value("Matemáticas I"))
                .andExpect(jsonPath("$.calificacion").value(8.5))
                .andExpect(jsonPath("$.fechaRegistro").value("11/02/2026"))
                .andReturn();

        // Assert
        log.info("Resultado: calificación 8.5 registrada para la inscripción 15, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // Una calificación nula se rechaza antes de invocar el servicio.
    @Test
    void registrar_calificacionNula_retorna400() throws Exception {
        // Arrange

        // Act + Assert
        MvcResult resultado = mockMvc.perform(post(ruta())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(comoJson(new CalificacionRequest(15L, null))))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errores").isArray())
                .andReturn();

        // Assert
        verifyNoInteractions(servicio);
        log.info("Resultado: calificación nula rechazada antes del servicio, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // La nota debe estar entre 0 y 10 inclusive.
    @ParameterizedTest
    @ValueSource(strings = {"-0.1", "10.1"})
    void registrar_calificacionFueraDeRango_retorna400(String calificacion) throws Exception {
        // Arrange
        String requestInvalido = comoJson(
                new CalificacionRequest(15L, new BigDecimal(calificacion)));

        // Act + Assert
        MvcResult resultado = mockMvc.perform(post(ruta())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errores").isArray())
                .andReturn();

        // Assert
        verifyNoInteractions(servicio);
        log.info("Resultado: calificación {} fuera de rango rechazada, HTTP {}",
                calificacion, resultado.getResponse().getStatus());
    }

    // Una inscripción no puede tener más de una calificación.
    @Test
    void registrar_inscripcionYaCalificada_retorna409() throws Exception {
        // Arrange
        String detalle = "La inscripción ya tiene una calificación registrada";
        when(servicio.registrar(any(CalificacionRequest.class)))
                .thenThrow(new ConflictoException(detalle));

        // Act + Assert
        MvcResult resultado = mockMvc.perform(post(ruta())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestValido()))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(detalle))
                .andReturn();

        // Assert
        log.info("Resultado: segunda calificación para inscripción 15 rechazada, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // Una inscripción inexistente no puede recibir una calificación.
    @Test
    void registrar_inscripcionInexistente_retorna404() throws Exception {
        // Arrange
        String detalle = "Inscripcion no encontrado con id: 15";
        when(servicio.registrar(any(CalificacionRequest.class)))
                .thenThrow(new RecursoNoEncontradoException(detalle));

        // Act + Assert
        MvcResult resultado = mockMvc.perform(post(ruta())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestValido()))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(detalle))
                .andReturn();

        // Assert
        log.info("Resultado: calificación rechazada por inscripción inexistente, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // La consulta devuelve la calificación con alumno e inscripción anidados.
    @Test
    void obtenerPorId_calificacionExistente_retornaCalificacion() throws Exception {
        // Arrange
        when(servicio.obtenerPorId(2L)).thenReturn(respuesta());

        // Act + Assert
        MvcResult resultado = mockMvc.perform(get(ruta() + "/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.inscripcion.alumno.matricula").value("A202500002"))
                .andExpect(jsonPath("$.inscripcion.grupo.periodo").value("2025-01"))
                .andExpect(jsonPath("$.calificacion").value(8.5))
                .andReturn();

        // Assert
        log.info("Resultado: calificación 2 consultada con nota 8.5, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // El listado serializa las calificaciones devueltas por el servicio.
    @Test
    void listar_conCalificaciones_retornaLista() throws Exception {
        // Arrange
        when(servicio.listar()).thenReturn(List.of(respuesta()));

        // Act + Assert
        MvcResult resultado = mockMvc.perform(get(ruta()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].calificacion").value(8.5))
                .andExpect(jsonPath("$[0].inscripcion.alumno.nombre").value("María Gómez Ramos"))
                .andReturn();

        // Assert
        log.info("Resultado: listado contiene calificación 8.5, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // Actualizar una calificación existente devuelve la nueva respuesta.
    @Test
    void actualizar_valorValido_retornaCalificacion() throws Exception {
        // Arrange
        when(servicio.actualizar(any(CalificacionRequest.class), eq(2L))).thenReturn(respuesta());

        // Act + Assert
        MvcResult resultado = mockMvc.perform(put(ruta() + "/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestValido()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.calificacion").value(8.5))
                .andReturn();

        // Assert
        log.info("Resultado: calificación 2 actualizada a 8.5, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // Una inscripción que ya tiene otra calificación responde 409 al actualizar.
    @Test
    void actualizar_inscripcionYaCalificada_retorna409() throws Exception {
        // Arrange
        String detalle = "La inscripción ya tiene otra calificación asignada";
        when(servicio.actualizar(any(CalificacionRequest.class), eq(2L)))
                .thenThrow(new ConflictoException(detalle));

        // Act + Assert
        MvcResult resultado = mockMvc.perform(put(ruta() + "/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestValido()))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(detalle))
                .andReturn();

        // Assert
        log.info("Resultado: actualización rechazada por inscripción ya calificada, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // Una calificación existente se elimina con HTTP 204.
    @Test
    void eliminar_calificacionExistente_retorna204() throws Exception {
        // Arrange

        // Act + Assert
        MvcResult resultado = mockMvc.perform(delete(ruta() + "/2"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""))
                .andReturn();

        // Assert
        log.info("Resultado: calificación 2 eliminada, HTTP {}",
                resultado.getResponse().getStatus());
    }

    private CalificacionResponse respuesta() {
        return new CalificacionResponse(
                2L,
                new DatosInscripcion(
                        new DatosAlumno("María Gómez Ramos", "A202500002", "maria.gomez@alumnos.com", "11/01/2025"),
                        new DatosGrupo("Matemáticas I", "Laura Martínez Martínez", "Aula 101", "2025-01"),
                        "11/02/2026"),
                new BigDecimal("8.5"),
                "11/02/2026");
    }
}
