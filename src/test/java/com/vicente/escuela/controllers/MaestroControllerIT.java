package com.vicente.escuela.controllers;

import com.vicente.escuela.dto.datos.DatosCurso;
import com.vicente.escuela.dto.maestros.MaestroRequest;
import com.vicente.escuela.dto.maestros.MaestroResponse;
import com.vicente.escuela.exceptions.ConflictoException;
import com.vicente.escuela.exceptions.EntidadRelacionadaException;
import com.vicente.escuela.services.CrudService;
import com.vicente.escuela.services.maestros.MaestroService;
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

// Valida el CRUD HTTP de maestros, datos únicos y cursos que imparten.
class MaestroControllerIT extends AbstractCrudControllerIT {

    private static final Logger log = LoggerFactory.getLogger(MaestroControllerIT.class);

    @MockitoBean
    private MaestroService servicio;

    @Override
    protected String ruta() {
        return "/api/maestros";
    }

    @Override
    protected String requestValido() {
        return comoJson(new MaestroRequest("Ana", "Pérez", "López", "ana@escuela.com", "5512345678"));
    }

    @Override
    protected CrudService<?, ?> servicioMock() {
        return servicio;
    }

    // Registrar un maestro válido devuelve su response con HTTP 201.
    @Test
    void registrar_datosValidos_retornaMaestro() throws Exception {
        // Arrange
        when(servicio.registrar(any(MaestroRequest.class))).thenReturn(respuestaSinCursos());

        // Act + Assert
        MvcResult resultado = mockMvc.perform(post(ruta())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestValido()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Ana Pérez López"))
                .andExpect(jsonPath("$.email").value("ana@escuela.com"))
                .andExpect(jsonPath("$.telefono").value("5512345678"))
                .andReturn();

        // Assert
        log.info("Resultado: maestro Ana Pérez López registrado, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // Un email con formato inválido debe rechazarse antes de invocar el servicio.
    @Test
    void registrar_emailInvalido_retorna400() throws Exception {
        // Arrange
        String requestInvalido = comoJson(
                new MaestroRequest("Ana", "Pérez", "López", "ana@", "5512345678"));

        // Act + Assert
        MvcResult resultado = mockMvc.perform(post(ruta())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errores").isArray())
                .andReturn();

        // Assert
        verify(servicio, never()).registrar(any(MaestroRequest.class));
        log.info("Resultado: email inválido rechazado antes del servicio, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // Un teléfono con menos de diez dígitos debe responder 400.
    @Test
    void registrar_telefonoInvalido_retorna400() throws Exception {
        // Arrange
        String requestInvalido = comoJson(
                new MaestroRequest("Ana", "Pérez", "López", "ana@escuela.com", "551234567"));

        // Act + Assert
        MvcResult resultado = mockMvc.perform(post(ruta())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errores").isArray())
                .andReturn();

        // Assert
        verify(servicio, never()).registrar(any(MaestroRequest.class));
        log.info("Resultado: teléfono inválido rechazado antes del servicio, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // Un email ya registrado debe responder 409.
    @Test
    void registrar_emailDuplicado_retorna409() throws Exception {
        // Arrange
        String detalle = "Ya existe un maestro registrado con ese email: ana@escuela.com";
        doThrow(new ConflictoException(detalle))
                .when(servicio).registrar(any(MaestroRequest.class));

        // Act + Assert
        MvcResult resultado = mockMvc.perform(post(ruta())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestValido()))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(detalle))
                .andReturn();

        // Assert
        log.info("Resultado: registro rechazado por email duplicado, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // Un teléfono ya registrado debe responder 409.
    @Test
    void registrar_telefonoDuplicado_retorna409() throws Exception {
        // Arrange
        String detalle = "Ya existe un maestro registrado con ese telefono: 5512345678";
        doThrow(new ConflictoException(detalle))
                .when(servicio).registrar(any(MaestroRequest.class));

        // Act + Assert
        MvcResult resultado = mockMvc.perform(post(ruta())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestValido()))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(detalle))
                .andReturn();

        // Assert
        log.info("Resultado: registro rechazado por teléfono duplicado, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // La respuesta de consulta incluye los cursos que imparte el maestro.
    @Test
    void obtenerPorId_maestroExistente_retornaMaestroConCursos() throws Exception {
        // Arrange
        when(servicio.obtenerPorId(1L)).thenReturn(respuestaConCursos());

        // Act + Assert
        MvcResult resultado = mockMvc.perform(get(ruta() + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Ana Pérez López"))
                .andExpect(jsonPath("$.cursos[0].nombre").value("Matemáticas I"))
                .andExpect(jsonPath("$.cursos[0].creditos").value(6))
                .andReturn();

        // Assert
        log.info("Resultado: consulta de Ana incluye el curso Matemáticas I, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // El listado devuelve y serializa los maestros recibidos del servicio.
    @Test
    void listar_conMaestros_retornaLista() throws Exception {
        // Arrange
        when(servicio.listar()).thenReturn(List.of(respuestaConCursos()));

        // Act + Assert
        MvcResult resultado = mockMvc.perform(get(ruta()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Ana Pérez López"))
                .andExpect(jsonPath("$[0].cursos[0].nombre").value("Matemáticas I"))
                .andReturn();

        // Assert
        log.info("Resultado: listado incluye a Ana y su curso Matemáticas I, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // Actualizar conservando email y teléfono propios no genera conflicto.
    @Test
    void actualizar_mismoEmailYTelefonoPropios_retorna200() throws Exception {
        // Arrange
        when(servicio.actualizar(any(MaestroRequest.class), eq(1L)))
                .thenReturn(respuestaSinCursos());

        // Act + Assert
        MvcResult resultado = mockMvc.perform(put(ruta() + "/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestValido()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ana@escuela.com"))
                .andExpect(jsonPath("$.telefono").value("5512345678"))
                .andReturn();

        // Assert
        log.info("Resultado: email y teléfono propios aceptados al actualizar, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // Un email que pertenece a otro maestro debe responder 409 al actualizar.
    @Test
    void actualizar_emailDeOtroMaestro_retorna409() throws Exception {
        // Arrange
        String detalle = "Ya existe un maestro registrado con ese email: ana@escuela.com";
        when(servicio.actualizar(any(MaestroRequest.class), eq(1L)))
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
        log.info("Resultado: actualización rechazada por email de otro maestro, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // Un teléfono que pertenece a otro maestro debe responder 409 al actualizar.
    @Test
    void actualizar_telefonoDeOtroMaestro_retorna409() throws Exception {
        // Arrange
        String detalle = "Ya existe un maestro registrado con ese telefono: 5512345678";
        when(servicio.actualizar(any(MaestroRequest.class), eq(1L)))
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
        log.info("Resultado: actualización rechazada por teléfono de otro maestro, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // Un maestro con grupos asignados no se puede eliminar.
    @Test
    void eliminar_conGrupos_retorna409() throws Exception {
        // Arrange
        String detalle = "No se puede eliminar el maestro ya que tiene grupos asignados";
        doThrow(new EntidadRelacionadaException(detalle)).when(servicio).eliminar(1L);

        // Act + Assert
        MvcResult resultado = mockMvc.perform(delete(ruta() + "/1"))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(detalle))
                .andReturn();

        // Assert
        log.info("Resultado: eliminación del maestro 1 rechazada por grupos asignados, HTTP {}",
                resultado.getResponse().getStatus());
    }

    private MaestroResponse respuestaSinCursos() {
        return new MaestroResponse(1L, "Ana Pérez López", "ana@escuela.com", "5512345678", List.of());
    }

    private MaestroResponse respuestaConCursos() {
        return new MaestroResponse(1L, "Ana Pérez López", "ana@escuela.com", "5512345678",
                List.of(new DatosCurso("Matemáticas I", "Fundamentos matemáticos", 6)));
    }
}
