package com.vicente.escuela.controllers;

import com.vicente.escuela.dto.datos.DatosAula;
import com.vicente.escuela.dto.datos.DatosCurso;
import com.vicente.escuela.dto.datos.DatosMaestro;
import com.vicente.escuela.dto.grupos.GrupoRequest;
import com.vicente.escuela.dto.grupos.GrupoResponse;
import com.vicente.escuela.exceptions.ConflictoException;
import com.vicente.escuela.exceptions.EntidadRelacionadaException;
import com.vicente.escuela.exceptions.RecursoNoEncontradoException;
import com.vicente.escuela.services.CrudService;
import com.vicente.escuela.services.grupos.GrupoService;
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
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Valida el CRUD HTTP de grupos, su periodo, relaciones y dependencias.
class GrupoControllerIT extends AbstractCrudControllerIT {

    private static final Logger log = LoggerFactory.getLogger(GrupoControllerIT.class);

    @MockitoBean
    private GrupoService servicio;

    @Override
    protected String ruta() {
        return "/api/grupos";
    }

    @Override
    protected String requestValido() {
        return comoJson(new GrupoRequest(2L, 7L, 3L, "2026-01"));
    }

    @Override
    protected String requestConIdNulo() {
        return comoJson(new GrupoRequest(null, 7L, 3L, "2026-01"));
    }

    @Override
    protected CrudService<?, ?> servicioMock() {
        return servicio;
    }

    // Un grupo válido devuelve sus relaciones y periodo con HTTP 201.
    @Test
    void registrar_datosValidos_retornaGrupo() throws Exception {
        // Arrange
        when(servicio.registrar(any(GrupoRequest.class))).thenReturn(grupoResponse());

        // Act + Assert
        MvcResult resultado = mockMvc.perform(post(ruta())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestValido()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.curso.nombre").value("Matemáticas I"))
                .andExpect(jsonPath("$.maestro.nombre").value("Laura Martínez Martínez"))
                .andExpect(jsonPath("$.aula.nombre").value("Aula 101"))
                .andExpect(jsonPath("$.horarios[0]").value("Lunes 08:00 - 10:00"))
                .andExpect(jsonPath("$.periodo").value("2026-01"))
                .andReturn();

        // Assert
        log.info("Resultado: grupo de Matemáticas I registrado para 2026-01, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // Una combinación de curso, maestro, aula y periodo duplicada responde 409.
    @Test
    void registrar_combinacionDuplicada_retorna409() throws Exception {
        // Arrange
        String detalle = "Ya existe un grupo con el mismo curso, maestro, aula y periodo";
        when(servicio.registrar(any(GrupoRequest.class)))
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
        log.info("Resultado: grupo duplicado para el periodo 2026-01 rechazado, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // El formato yyyy-MM se valida antes de invocar el servicio.
    @Test
    void registrar_periodoFormatoInvalido_retorna400() throws Exception {
        // Arrange
        String requestInvalido = comoJson(new GrupoRequest(2L, 7L, 3L, "2026-13"));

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
        log.info("Resultado: periodo 2026-13 rechazado antes del servicio, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // Un curso referenciado que no existe responde 404.
    @Test
    void registrar_cursoInexistente_retorna404() throws Exception {
        // Arrange
        String detalle = "Curso no encontrado con id: 2";
        when(servicio.registrar(any(GrupoRequest.class)))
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
        log.info("Resultado: grupo rechazado por curso inexistente, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // La consulta serializa curso, maestro, aula, horarios y periodo del grupo.
    @Test
    void obtenerPorId_grupoExistente_retornaGrupoConHorarios() throws Exception {
        // Arrange
        when(servicio.obtenerPorId(1L)).thenReturn(grupoResponse());

        // Act + Assert
        MvcResult resultado = mockMvc.perform(get(ruta() + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.curso.nombre").value("Matemáticas I"))
                .andExpect(jsonPath("$.maestro.email").value("laura@escuela.com"))
                .andExpect(jsonPath("$.aula.capacidad").value(30))
                .andExpect(jsonPath("$.horarios[0]").value("Lunes 08:00 - 10:00"))
                .andExpect(jsonPath("$.periodo").value("2026-01"))
                .andReturn();

        // Assert
        log.info("Resultado: grupo 1 consultado con su horario, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // El listado serializa los grupos con sus datos relacionados.
    @Test
    void listar_conGrupos_retornaLista() throws Exception {
        // Arrange
        when(servicio.listar()).thenReturn(List.of(grupoResponse()));

        // Act + Assert
        MvcResult resultado = mockMvc.perform(get(ruta()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].curso.nombre").value("Matemáticas I"))
                .andExpect(jsonPath("$[0].aula.nombre").value("Aula 101"))
                .andExpect(jsonPath("$[0].periodo").value("2026-01"))
                .andReturn();

        // Assert
        log.info("Resultado: listado incluye grupo de Matemáticas I, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // Actualizar el grupo devuelve sus datos con HTTP 200.
    @Test
    void actualizar_datosValidos_retornaGrupo() throws Exception {
        // Arrange
        when(servicio.actualizar(any(GrupoRequest.class), eq(1L))).thenReturn(grupoResponse());

        // Act + Assert
        MvcResult resultado = mockMvc.perform(put(ruta() + "/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestValido()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.periodo").value("2026-01"))
                .andReturn();

        // Assert
        log.info("Resultado: grupo 1 actualizado para el periodo 2026-01, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // La misma combinación de otro grupo no se puede asignar al actualizar.
    @Test
    void actualizar_combinacionDeOtroGrupo_retorna409() throws Exception {
        // Arrange
        String detalle = "Ya existe un grupo con el mismo curso, maestro, aula y periodo";
        when(servicio.actualizar(any(GrupoRequest.class), eq(1L)))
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
        log.info("Resultado: actualización rechazada por combinación de grupo duplicada, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // El periodo de una actualización también debe respetar el formato yyyy-MM.
    @Test
    void actualizar_periodoFormatoInvalido_retorna400() throws Exception {
        // Arrange
        String requestInvalido = comoJson(new GrupoRequest(2L, 7L, 3L, "2026-1"));

        // Act + Assert
        MvcResult resultado = mockMvc.perform(put(ruta() + "/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errores").isArray())
                .andReturn();

        // Assert
        verifyNoInteractions(servicio);
        log.info("Resultado: actualización rechazada por periodo 2026-1, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // Un grupo con inscripciones no se puede eliminar.
    @Test
    void eliminar_conInscripciones_retorna409() throws Exception {
        // Arrange
        String detalle = "No se puede eliminar el grupo porque tiene inscripciones asociadas";
        doThrow(new EntidadRelacionadaException(detalle)).when(servicio).eliminar(1L);

        // Act + Assert
        MvcResult resultado = mockMvc.perform(delete(ruta() + "/1"))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(detalle))
                .andReturn();

        // Assert
        log.info("Resultado: eliminación del grupo 1 rechazada por inscripciones, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // Un grupo con horarios no se puede eliminar.
    @Test
    void eliminar_conHorarios_retorna409() throws Exception {
        // Arrange
        String detalle = "No se puede eliminar el grupo porque tiene horarios asociados";
        doThrow(new EntidadRelacionadaException(detalle)).when(servicio).eliminar(1L);

        // Act + Assert
        MvcResult resultado = mockMvc.perform(delete(ruta() + "/1"))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(detalle))
                .andReturn();

        // Assert
        log.info("Resultado: eliminación del grupo 1 rechazada por horarios, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // Un grupo sin inscripciones ni horarios se elimina con HTTP 204.
    @Test
    void eliminar_sinInscripcionesNiHorarios_retorna204() throws Exception {
        // Arrange

        // Act + Assert
        MvcResult resultado = mockMvc.perform(delete(ruta() + "/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""))
                .andReturn();

        // Assert
        log.info("Resultado: grupo 1 eliminado sin relaciones, HTTP {}",
                resultado.getResponse().getStatus());
    }

    private GrupoResponse grupoResponse() {
        return new GrupoResponse(
                1L,
                new DatosCurso("Matemáticas I", "Fundamentos matemáticos", 6),
                new DatosMaestro("Laura Martínez Martínez", "laura@escuela.com", "5551010789"),
                new DatosAula("Aula 101", 30),
                List.of("Lunes 08:00 - 10:00"),
                "2026-01");
    }
}
