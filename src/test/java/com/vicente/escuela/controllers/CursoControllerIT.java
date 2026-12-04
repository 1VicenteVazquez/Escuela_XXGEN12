package com.vicente.escuela.controllers;

import com.vicente.escuela.dto.cursos.CursoRequest;
import com.vicente.escuela.dto.cursos.CursoResponse;
import com.vicente.escuela.exceptions.ConflictoException;
import com.vicente.escuela.exceptions.EntidadRelacionadaException;
import com.vicente.escuela.services.CrudService;
import com.vicente.escuela.services.cursos.CursoService;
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

// Valida el CRUD HTTP de cursos y sus reglas de nombre único y créditos.
class CursoControllerIT extends AbstractCrudControllerIT {

    private static final Logger log = LoggerFactory.getLogger(CursoControllerIT.class);

    @MockitoBean
    private CursoService servicio;

    @Override
    protected String ruta() {
        return "/api/cursos";
    }

    @Override
    protected String requestValido() {
        return comoJson(new CursoRequest("Matemáticas I", "Fundamentos matemáticos", 6));
    }

    @Override
    protected CrudService<?, ?> servicioMock() {
        return servicio;
    }

    // El registro válido devuelve el DTO creado con HTTP 201.
    @Test
    void registrar_datosValidos_retornaCurso() throws Exception {
        // Arrange
        when(servicio.registrar(any(CursoRequest.class)))
                .thenReturn(new CursoResponse(
                        1L,
                        "Matemáticas I",
                        "Fundamentos matemáticos",
                        6));

        // Act + Assert
        MvcResult resultado = mockMvc.perform(post(ruta())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestValido()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Matemáticas I"))
                .andExpect(jsonPath("$.descripcion").value("Fundamentos matemáticos"))
                .andExpect(jsonPath("$.creditos").value(6))
                .andReturn();

        // Assert
        log.info("Resultado: curso Matemáticas I registrado con {} créditos, HTTP {}",
                6, resultado.getResponse().getStatus());
    }

    // Un nombre duplicado debe responder 409 con formato ProblemDetail.
    @Test
    void registrar_nombreDuplicado_retorna409() throws Exception {
        // Arrange
        String detalle = "Ya existe un curso con ese nombre";
        doThrow(new ConflictoException(detalle))
                .when(servicio).registrar(any(CursoRequest.class));

        // Act + Assert
        MvcResult resultado = mockMvc.perform(post(ruta())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestValido()))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(detalle))
                .andReturn();

        // Assert
        log.info("Resultado: registro rechazado por nombre de curso duplicado, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // Los créditos deben ser positivos; el request inválido no llega al servicio.
    @Test
    void registrar_creditosCero_retorna400() throws Exception {
        // Arrange
        String requestInvalido = comoJson(
                new CursoRequest("Matemáticas I", "Fundamentos matemáticos", 0));

        // Act + Assert
        MvcResult resultado = mockMvc.perform(post(ruta())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errores").isArray())
                .andReturn();

        // Assert
        verify(servicio, never()).registrar(any(CursoRequest.class));
        log.info("Resultado: créditos cero rechazados antes del servicio, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // La consulta devuelve y serializa los datos del curso.
    @Test
    void obtenerPorId_cursoExistente_retornaCurso() throws Exception {
        // Arrange
        when(servicio.obtenerPorId(1L))
                .thenReturn(new CursoResponse(1L, "Matemáticas I", "Fundamentos matemáticos", 6));

        // Act + Assert
        MvcResult resultado = mockMvc.perform(get(ruta() + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Matemáticas I"))
                .andExpect(jsonPath("$.creditos").value(6))
                .andReturn();

        // Assert
        log.info("Resultado: curso Matemáticas I consultado, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // El listado serializa los cursos devueltos por el servicio.
    @Test
    void listar_conCursos_retornaLista() throws Exception {
        // Arrange
        when(servicio.listar()).thenReturn(List.of(
                new CursoResponse(1L, "Matemáticas I", "Fundamentos matemáticos", 6)));

        // Act + Assert
        MvcResult resultado = mockMvc.perform(get(ruta()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nombre").value("Matemáticas I"))
                .andExpect(jsonPath("$[0].creditos").value(6))
                .andReturn();

        // Assert
        log.info("Resultado: listado contiene Matemáticas I, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // Actualizar un curso conservando su nombre responde con el curso actualizado.
    @Test
    void actualizar_mismoNombrePropio_retorna200() throws Exception {
        // Arrange
        when(servicio.actualizar(any(CursoRequest.class), eq(1L)))
                .thenReturn(new CursoResponse(1L, "Matemáticas I", "Fundamentos", 8));

        // Act + Assert
        MvcResult resultado = mockMvc.perform(put(ruta() + "/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(comoJson(new CursoRequest("Matemáticas I", "Fundamentos", 8))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Matemáticas I"))
                .andExpect(jsonPath("$.creditos").value(8))
                .andReturn();

        // Assert
        log.info("Resultado: curso Matemáticas I actualizado a {} créditos, HTTP {}",
                8, resultado.getResponse().getStatus());
    }

    // Un nombre perteneciente a otro curso debe responder 409.
    @Test
    void actualizar_nombreDeOtroCurso_retorna409() throws Exception {
        // Arrange
        String detalle = "Ya existe un curso con ese nombre";
        when(servicio.actualizar(any(CursoRequest.class), eq(1L)))
                .thenThrow(new ConflictoException(detalle));

        // Act + Assert
        MvcResult resultado = mockMvc.perform(put(ruta() + "/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(comoJson(new CursoRequest("Bases de Datos", "SQL", 5))))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(detalle))
                .andReturn();

        // Assert
        log.info("Resultado: actualización rechazada por nombre Bases de Datos duplicado, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // Un curso con grupos asociados no se puede eliminar.
    @Test
    void eliminar_conGrupos_retorna409() throws Exception {
        // Arrange
        String detalle = "No se puede eliminar el curso porque tiene grupos asignados";
        doThrow(new EntidadRelacionadaException(detalle)).when(servicio).eliminar(1L);

        // Act + Assert
        MvcResult resultado = mockMvc.perform(delete(ruta() + "/1"))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(detalle))
                .andReturn();

        // Assert
        log.info("Resultado: eliminación del curso 1 rechazada por grupos asociados, HTTP {}",
                resultado.getResponse().getStatus());
    }
}
