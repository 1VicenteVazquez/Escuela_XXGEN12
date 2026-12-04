package com.vicente.escuela.controllers;

import com.vicente.escuela.exceptions.*; import com.vicente.escuela.services.CrudService;
import org.junit.jupiter.api.Test; import org.junit.jupiter.params.ParameterizedTest; import org.junit.jupiter.params.provider.ValueSource;
import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired; import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc; import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles; import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;
import java.util.List;
import static org.mockito.ArgumentMatchers.any; import static org.mockito.ArgumentMatchers.eq; import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Comparte pruebas HTTP para cada recurso; cada subclase aporta ruta, request y mock de servicio.
@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test")
abstract class AbstractCrudControllerIT {
    private static final Logger log = LoggerFactory.getLogger(AbstractCrudControllerIT.class);


    @Autowired protected MockMvc mockMvc;
    @Autowired protected ObjectMapper objectMapper;
    protected abstract String ruta(); protected abstract String requestValido();
    protected abstract CrudService<?,?> servicioMock();
    protected String requestConIdNulo(){return "{}";}
    protected String comoJson(Object request) {
        try {
            return objectMapper.writeValueAsString(request);
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo serializar el request de prueba", e);
        }
    }
    @SuppressWarnings("rawtypes") private CrudService servicio(){return (CrudService)servicioMock();}

    // Una colección vacía es una respuesta válida y debe producir HTTP 200.
    @Test @SuppressWarnings("unchecked") void listar_sinRegistros_retorna200() throws Exception {
        when(servicio().listar()).thenReturn(List.of());
        mockMvc.perform(get(ruta()))
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .json("[]"));}

    // Un registro existente debe regresar HTTP 200 con el cuerpo del servicio.
    @Test
    @SuppressWarnings("unchecked")
    void obtenerPorId_registroExistente_retorna200() throws Exception {
        // Arrange: null puede convertirse a cualquier tipo de respuesta del CrudService.
        when(servicio().obtenerPorId(1L)).thenReturn(null);

        // Act + Assert
        mockMvc.perform(get(ruta() + "/1"))
                .andExpect(status().isOk());
    }
    // La excepción de dominio se representa como ProblemDetail 404 y conserva su detalle.
    @Test @SuppressWarnings("unchecked") void obtenerPorId_idInexistente_retorna404ProblemDetail() throws Exception {when(servicio().obtenerPorId(999L)).thenThrow(new RecursoNoEncontradoException("Registro no encontrado con id: 999")); mockMvc.perform(get(ruta()+"/999")).andExpect(status().isNotFound()).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).andExpect(jsonPath("$.detail").value("Registro no encontrado con id: 999"));}
    // El DTO válido llega al servicio y el endpoint POST devuelve 201 Created.
    @Test
    @SuppressWarnings("unchecked")
    void registrar_requestValido_retorna201() throws Exception {
        // Arrange: se configura respuesta nula compatible con el tipo genérico del servicio.
        when(servicio().registrar(any())).thenReturn(null);

        // Act + Assert
        mockMvc.perform(post(ruta())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestValido()))
                .andExpect(status().isCreated());
    }
    // Una regla de negocio que falla se expone como HTTP 409, no como error interno.
    @Test @SuppressWarnings("unchecked") void registrar_duplicado_retorna409ProblemDetail() throws Exception {
        doThrow(new ConflictoException("Conflicto de prueba"))
                .when(servicio()).registrar(any());
        mockMvc.perform(post(ruta())
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestValido())).andExpect(status()
                .isConflict()).andExpect(content()
                .contentTypeCompatibleWith(MediaType
                        .APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail")
                        .value("Conflicto de prueba"));}


    // Las restricciones Jakarta del body se evalúan antes de llamar al servicio.
    @Test void registrar_bodyVacio_retorna400ConErrores() throws Exception {
        mockMvc.perform(post(ruta()).contentType(MediaType.APPLICATION_JSON)
                .content("{}")).andExpect(status()
                .isBadRequest()).andExpect(content()
                .contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail")
                        .value("Los datos enviados no son válidos."))
                .andExpect(jsonPath("$.errores").isArray());}


    // Cuerpos ausentes o IDs referenciados nulos deben responder 400.
    @Test void registrar_sinBody_retorna400() throws Exception {
        mockMvc.perform(post(ruta()).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());}


    @Test void registrar_idEnBodyNulo_retorna400() throws Exception {
        mockMvc.perform(post(ruta()).contentType(MediaType.APPLICATION_JSON)
                .content(requestConIdNulo())).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores").isArray());}


    // IDs de ruta deben ser positivos; cero y negativos no alcanzan el servicio.
    @ParameterizedTest
    @ValueSource(longs = {0L, -1L})
    void obtenerPorId_idNoPositivo_retorna400(long id) throws Exception {
        // Act + Assert
        var resultado = mockMvc.perform(get(ruta() + "/" + id))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errores").isArray())
                .andReturn();

        // Assert
        log.info("Resultado: ID {} rechazado en {}, HTTP {}", id, ruta(),
                resultado.getResponse().getStatus());
    }
    // PUT válido actualiza y responde 200; un ID que no existe se traduce a 404.
    @Test
    @SuppressWarnings("unchecked")
    void actualizar_requestValido_retorna200() throws Exception {
        // Arrange: se configura respuesta nula compatible con el tipo genérico del servicio.
        when(servicio().actualizar(any(), eq(1L))).thenReturn(null);

        // Act + Assert
        mockMvc.perform(put(ruta() + "/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestValido()))
                .andExpect(status().isOk());
    }

    @Test @SuppressWarnings("unchecked") void actualizar_idInexistente_retorna404() throws Exception {
        when(servicio().actualizar(any(),eq(999L)))
                .thenThrow(new RecursoNoEncontradoException("No encontrado"));
        mockMvc.perform(put(ruta()+"/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestValido())).andExpect(status()
                .isNotFound()).andExpect(content()
                .contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));}


    // DELETE exitoso responde 204 sin cuerpo y una entidad faltante responde 404.
    @Test @SuppressWarnings("unchecked") void eliminar_idValido_retorna204() throws Exception {
        doNothing().when(servicio()).eliminar(1L);
        mockMvc.perform(delete(ruta()+"/1"))
                .andExpect(status().isNoContent());}


    @Test @SuppressWarnings("unchecked") void eliminar_idInexistente_retorna404() throws Exception {
        doThrow(new RecursoNoEncontradoException("No encontrado")).when(servicio()).eliminar(999L);
        mockMvc.perform(delete(ruta()+"/999")).andExpect(status()
                .isNotFound()).andExpect(content()
                .contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));}


    // Las dependencias que bloquean un DELETE se representan como HTTP 409 ProblemDetail.
    @Test @SuppressWarnings("unchecked") void eliminar_entidadRelacionada_retorna409ProblemDetail() throws Exception {
        doThrow(new EntidadRelacionadaException("El recurso tiene registros relacionados"))
                .when(servicio()).eliminar(1L);
        mockMvc.perform(delete(ruta()+"/1")).andExpect(status()
                .isConflict()).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail")
                        .value("El recurso tiene registros relacionados"));}


    // El handler genérico oculta el detalle interno y responde ProblemDetail 500.
    @Test @SuppressWarnings("unchecked") void listar_errorInterno_retorna500ProblemDetail() throws Exception {
        when(servicio().listar()).thenThrow(new RuntimeException("error interno de prueba"));
        mockMvc.perform(get(ruta())).andExpect(status()
                .isInternalServerError()).andExpect(content()
                .contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail")
                        .value("Error interno del servidor. Contacte al administrador."));}
}
