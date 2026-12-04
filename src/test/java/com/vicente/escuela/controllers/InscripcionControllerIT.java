package com.vicente.escuela.controllers;

import com.vicente.escuela.dto.datos.DatosAlumno;
import com.vicente.escuela.dto.datos.DatosGrupo;
import com.vicente.escuela.dto.inscripciones.InscripcionRequest;
import com.vicente.escuela.dto.inscripciones.InscripcionResponse;
import com.vicente.escuela.exceptions.ConflictoException;
import com.vicente.escuela.exceptions.EntidadRelacionadaException;
import com.vicente.escuela.exceptions.RecursoNoEncontradoException;
import com.vicente.escuela.services.CrudService;
import com.vicente.escuela.services.inscripciones.InscripcionService;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Valida el CRUD HTTP de inscripciones, unicidad y dependencia de calificaciones.
class InscripcionControllerIT extends AbstractCrudControllerIT {

    private static final Logger log = LoggerFactory.getLogger(InscripcionControllerIT.class);

    @MockitoBean
    private InscripcionService servicio;

    @Override
    protected String ruta() {
        return "/api/inscripciones";
    }

    @Override
    protected String requestValido() {
        return comoJson(new InscripcionRequest(10L, 5L));
    }

    @Override
    protected String requestConIdNulo() {
        return comoJson(new InscripcionRequest(null, 5L));
    }

    @Override
    protected CrudService<?, ?> servicioMock() {
        return servicio;
    }

    // Registrar devuelve la inscripción con alumno, grupo y calificación null.
    @Test
    void registrar_datosValidos_retornaInscripcion() throws Exception {
        // Arrange
        when(servicio.registrar(any(InscripcionRequest.class))).thenReturn(respuesta());

        // Act + Assert
        MvcResult resultado = mockMvc.perform(post(ruta())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestValido()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.alumno.nombre").value("Juan Pérez López"))
                .andExpect(jsonPath("$.grupo.curso").value("Matemáticas I"))
                .andExpect(jsonPath("$.calificacion").value(org.hamcrest.Matchers.nullValue()))
                .andExpect(jsonPath("$.fechaInscripcion").value("11/02/2026"))
                .andReturn();

        // Assert
        log.info("Resultado: inscripción 1 de Juan Pérez López registrada, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // Un alumno no se puede inscribir dos veces al mismo grupo.
    @Test
    void registrar_alumnoYGrupoDuplicados_retorna409() throws Exception {
        // Arrange
        String detalle = "El alumno ya está inscrito en ese grupo";
        when(servicio.registrar(any(InscripcionRequest.class)))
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
        log.info("Resultado: inscripción duplicada del alumno 10 al grupo 5 rechazada, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // Un alumno referenciado inexistente responde 404.
    @Test
    void registrar_alumnoInexistente_retorna404() throws Exception {
        // Arrange
        String detalle = "Alumno no encontrado con id: 10";
        when(servicio.registrar(any(InscripcionRequest.class)))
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
        log.info("Resultado: inscripción rechazada por alumno inexistente, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // Un grupo referenciado inexistente responde 404.
    @Test
    void registrar_grupoInexistente_retorna404() throws Exception {
        // Arrange
        String detalle = "Grupo no encontrado con id: 5";
        when(servicio.registrar(any(InscripcionRequest.class)))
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
        log.info("Resultado: inscripción rechazada por grupo inexistente, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // La consulta serializa los datos resumidos de alumno y grupo.
    @Test
    void obtenerPorId_inscripcionExistente_retornaInscripcion() throws Exception {
        // Arrange
        when(servicio.obtenerPorId(1L)).thenReturn(respuesta());

        // Act + Assert
        MvcResult resultado = mockMvc.perform(get(ruta() + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alumno.matricula").value("A202500001"))
                .andExpect(jsonPath("$.grupo.periodo").value("2026-01"))
                .andExpect(jsonPath("$.calificacion").value(org.hamcrest.Matchers.nullValue()))
                .andReturn();

        // Assert
        log.info("Resultado: inscripción 1 consultada para el periodo 2026-01, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // El listado contiene las inscripciones que devuelve el servicio.
    @Test
    void listar_conInscripciones_retornaLista() throws Exception {
        // Arrange
        when(servicio.listar()).thenReturn(List.of(respuesta()));

        // Act + Assert
        MvcResult resultado = mockMvc.perform(get(ruta()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].alumno.nombre").value("Juan Pérez López"))
                .andExpect(jsonPath("$[0].grupo.curso").value("Matemáticas I"))
                .andReturn();

        // Assert
        log.info("Resultado: listado contiene la inscripción de Juan Pérez López, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // Actualizar con alumno y grupo válidos devuelve HTTP 200.
    @Test
    void actualizar_otroGrupoValido_retornaInscripcion() throws Exception {
        // Arrange
        when(servicio.actualizar(any(InscripcionRequest.class), eq(1L))).thenReturn(respuesta());

        // Act + Assert
        MvcResult resultado = mockMvc.perform(put(ruta() + "/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(comoJson(new InscripcionRequest(10L, 6L))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.grupo.periodo").value("2026-01"))
                .andReturn();

        // Assert
        log.info("Resultado: inscripción 1 actualizada a otro grupo válido, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // La combinación ya asignada a otra inscripción responde 409 al actualizar.
    @Test
    void actualizar_combinacionYaExistente_retorna409() throws Exception {
        // Arrange
        String detalle = "El alumno ya está inscrito en ese grupo";
        when(servicio.actualizar(any(InscripcionRequest.class), eq(1L)))
                .thenThrow(new ConflictoException(detalle));

        // Act + Assert
        MvcResult resultado = mockMvc.perform(put(ruta() + "/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestValido()))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(detalle))
                .andReturn();

        // Assert
        log.info("Resultado: actualización rechazada por alumno y grupo duplicados, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // Una inscripción con calificación asociada no se puede eliminar.
    @Test
    void eliminar_conCalificacion_retorna409() throws Exception {
        // Arrange
        String detalle = "No se puede eliminar la inscripción porque tiene una calificación asociada";
        doThrow(new EntidadRelacionadaException(detalle)).when(servicio).eliminar(1L);

        // Act + Assert
        MvcResult resultado = mockMvc.perform(delete(ruta() + "/1"))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(detalle))
                .andReturn();

        // Assert
        log.info("Resultado: eliminación de inscripción 1 rechazada por calificación, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // Una inscripción sin calificación asociada se elimina con HTTP 204.
    @Test
    void eliminar_sinCalificacion_retorna204() throws Exception {
        // Arrange

        // Act + Assert
        MvcResult resultado = mockMvc.perform(delete(ruta() + "/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""))
                .andReturn();

        // Assert
        log.info("Resultado: inscripción 1 eliminada sin calificación, HTTP {}",
                resultado.getResponse().getStatus());
    }

    private InscripcionResponse respuesta() {
        return new InscripcionResponse(
                1L,
                new DatosAlumno("Juan Pérez López", "A202500001", "juan.perez@alumnos.com", "10/01/2025"),
                new DatosGrupo("Matemáticas I", "Laura Martínez Martínez", "Aula 101", "2026-01"),
                null,
                "11/02/2026");
    }
}
