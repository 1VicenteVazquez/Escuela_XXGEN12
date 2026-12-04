package com.vicente.escuela.controllers;

import com.vicente.escuela.dto.aulas.AulaRequest;
import com.vicente.escuela.dto.aulas.AulaResponse;
import com.vicente.escuela.exceptions.ConflictoException;
import com.vicente.escuela.exceptions.EntidadRelacionadaException;
import com.vicente.escuela.services.CrudService;
import com.vicente.escuela.services.aulas.AulaService;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MvcResult;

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

// Valida el CRUD HTTP de aulas y sus reglas de nombre único y capacidad.
class AulaControllerIT extends AbstractCrudControllerIT {

    private static final Logger log = LoggerFactory.getLogger(AulaControllerIT.class);

    @MockitoBean
    private AulaService servicio;

    @Override
    protected String ruta() {
        return "/api/aulas";
    }

    @Override
    protected String requestValido() {
        return comoJson(new AulaRequest("Aula 101", 30));
    }

    @Override
    protected CrudService<?, ?> servicioMock() {
        return servicio;
    }

    // Un nombre existente debe responder 409 con el detalle del conflicto.
    @Test
    void registrar_nombreDuplicado_retorna409() throws Exception {
        // Arrange
        String detalle = "Ya existe un Aula registrada con ese nombre: Aula 101";
        doThrow(new ConflictoException(detalle))
                .when(servicio).registrar(any(AulaRequest.class));

        // Act + Assert
        MvcResult resultado = mockMvc.perform(post(ruta())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestValido()))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(detalle))
                .andReturn();

        // Assert
        log.info("Resultado: registro de Aula 101 rechazado por nombre duplicado, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // La capacidad debe ser positiva; el request inválido no debe llegar al servicio.
    @Test
    void registrar_capacidadCero_retorna400() throws Exception {
        // Arrange
        String requestInvalido = comoJson(new AulaRequest("Aula 101", 0));

        // Act + Assert
        MvcResult resultado = mockMvc.perform(post(ruta())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errores").isArray())
                .andReturn();

        // Assert
        verify(servicio, never()).registrar(any(AulaRequest.class));
        log.info("Resultado: capacidad cero rechazada antes del servicio, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // Un aula existente debe serializar sus datos en la respuesta HTTP.
    @Test
    void obtenerPorId_aulaExistente_retornaAula() throws Exception {
        // Arrange
        when(servicio.obtenerPorId(1L)).thenReturn(new AulaResponse(1L, "Aula 101", 30));

        // Act + Assert
        MvcResult resultado = mockMvc.perform(get(ruta() + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Aula 101"))
                .andExpect(jsonPath("$.capacidad").value(30))
                .andReturn();

        // Assert
        log.info("Resultado: Aula 101 consultada con capacidad {}, HTTP {}",
                30,
                resultado.getResponse().getStatus());
    }

    // Actualizar conservando el nombre propio debe responder con el aula actualizada.
    @Test
    void actualizar_mismoNombrePropio_retorna200() throws Exception {
        // Arrange
        when(servicio.actualizar(any(AulaRequest.class), eq(1L)))
                .thenReturn(new AulaResponse(1L, "Aula 101", 35));

        // Act + Assert
        MvcResult resultado = mockMvc.perform(put(ruta() + "/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(comoJson(new AulaRequest("Aula 101", 35))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Aula 101"))
                .andExpect(jsonPath("$.capacidad").value(35))
                .andReturn();

        // Assert
        log.info("Resultado: Aula 101 actualizada a capacidad 35, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // Usar el nombre de otra aula debe responder 409 y conservar el detalle.
    @Test
    void actualizar_nombreDeOtraAula_retorna409() throws Exception {
        // Arrange
        String detalle = "Ya existe un Aula registrada con ese nombre: Aula 202";
        when(servicio.actualizar(any(AulaRequest.class), eq(1L)))
                .thenThrow(new ConflictoException(detalle));

        // Act + Assert
        MvcResult resultado = mockMvc.perform(put(ruta() + "/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(comoJson(new AulaRequest("Aula 202", 35))))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(detalle))
                .andReturn();

        // Assert
        log.info("Resultado: actualización con nombre Aula 202 duplicado rechazada, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // Un aula con grupos asignados no se puede eliminar.
    @Test
    void eliminar_conGrupos_retorna409() throws Exception {
        // Arrange
        String detalle = "No se puede eliminar el aula porque tiene grupos relacionados";
        doThrow(new EntidadRelacionadaException(detalle)).when(servicio).eliminar(1L);

        // Act + Assert
        MvcResult resultado = mockMvc.perform(delete(ruta() + "/1"))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(detalle))
                .andReturn();

        // Assert
        log.info("Resultado: eliminación del Aula 1 rechazada por grupos relacionados, HTTP {}",
                resultado.getResponse().getStatus());
    }
}
