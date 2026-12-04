package com.vicente.escuela.controllers;

import com.vicente.escuela.dto.datos.DatosGrupo;
import com.vicente.escuela.dto.horarios.HorarioRequest;
import com.vicente.escuela.dto.horarios.HorarioResponse;
import com.vicente.escuela.exceptions.ConflictoException;
import com.vicente.escuela.exceptions.DatoInvalidoException;
import com.vicente.escuela.exceptions.RecursoNoEncontradoException;
import com.vicente.escuela.services.CrudService;
import com.vicente.escuela.services.horarios.HorarioService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Valida el CRUD HTTP de horarios, sus horas, traslapes y datos de grupo.
class HorarioControllerIT extends AbstractCrudControllerIT {

    private static final Logger log = LoggerFactory.getLogger(HorarioControllerIT.class);

    @MockitoBean
    private HorarioService servicio;

    @Override
    protected String ruta() {
        return "/api/horarios";
    }

    @Override
    protected String requestValido() {
        return comoJson(new HorarioRequest(1L, "Lunes", "08:00", "10:00"));
    }

    @Override
    protected String requestConIdNulo() {
        return comoJson(new HorarioRequest(null, "Lunes", "08:00", "10:00"));
    }

    @Override
    protected CrudService<?, ?> servicioMock() {
        return servicio;
    }


    // Registrar un horario válido devuelve el grupo y el rango horario.
    @Test
    void registrar_datosValidos_retornaHorario() throws Exception {
        // Arrange
        when(servicio.registrar(any(HorarioRequest.class))).thenReturn(horarioResponse());

        // Act + Assert
        MvcResult resultado = mockMvc.perform(post(ruta())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestValido()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.grupo.curso").value("Matemáticas I"))
                .andExpect(jsonPath("$.grupo.aula").value("Aula 101"))
                .andExpect(jsonPath("$.grupo.periodo").value("2026-01"))
                .andExpect(jsonPath("$.horario").value("Lunes 08:00 - 10:00"))
                .andReturn();

        // Assert
        log.info("Resultado: horario del grupo 1 registrado, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // Las horas deben tener el formato HH:mm y fallar antes de llegar al servicio.
    @ParameterizedTest
    @CsvSource({"8:00,10:00", "08:00,25:00"})
    void registrar_formatoHoraInvalido_retorna400(String inicio, String fin) throws Exception {
        // Arrange
        String requestInvalido = comoJson(new HorarioRequest(1L, "Lunes", inicio, fin));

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
        log.info("Resultado: hora inválida {}–{} rechazada antes del servicio, HTTP {}",
                inicio, fin, resultado.getResponse().getStatus());
    }

    // Un rango incoherente se traduce a HTTP 400 desde el error de dominio.
    @Test
    void registrar_horaInicioMayorAHoraFin_retorna400() throws Exception {
        // Arrange
        when(servicio.registrar(any(HorarioRequest.class)))
                .thenThrow(new DatoInvalidoException("La hora de fin debe ser posterior a la hora de inicio"));

        // Act + Assert
        MvcResult resultado = mockMvc.perform(post(ruta())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(comoJson(new HorarioRequest(1L, "Lunes", "10:00", "08:00"))))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("La hora de fin debe ser posterior a la hora de inicio"))
                .andReturn();

        // Assert
        log.info("Resultado: rango con hora de inicio posterior rechazado, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // Un grupo que no existe responde 404 al registrar el horario.
    @Test
    void registrar_grupoInexistente_retorna404() throws Exception {
        // Arrange
        String detalle = "Grupo no encontrado con id: 1";
        when(servicio.registrar(any(HorarioRequest.class)))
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
        log.info("Resultado: horario rechazado por grupo inexistente, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // Un traslape reportado por el servicio responde 409.
    @Test
    void registrar_traslapeEnGrupo_retorna409() throws Exception {
        // Arrange
        String detalle = "El grupo ya tiene un horario traslapado ese día";
        when(servicio.registrar(any(HorarioRequest.class)))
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
        log.info("Resultado: horario rechazado por traslape en el grupo, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // La consulta devuelve el horario junto con el resumen de su grupo.
    @Test
    void obtenerPorId_horarioExistente_retornaHorario() throws Exception {
        // Arrange
        when(servicio.obtenerPorId(1L)).thenReturn(horarioResponse());

        // Act + Assert
        MvcResult resultado = mockMvc.perform(get(ruta() + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.grupo.curso").value("Matemáticas I"))
                .andExpect(jsonPath("$.grupo.maestro").value("Laura Martínez Martínez"))
                .andExpect(jsonPath("$.horario").value("Lunes 08:00 - 10:00"))
                .andReturn();

        // Assert
        log.info("Resultado: horario 1 consultado con su grupo, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // El listado serializa los horarios devueltos por el servicio.
    @Test
    void listar_conHorarios_retornaLista() throws Exception {
        // Arrange
        when(servicio.listar()).thenReturn(List.of(horarioResponse()));

        // Act + Assert
        MvcResult resultado = mockMvc.perform(get(ruta()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].horario").value("Lunes 08:00 - 10:00"))
                .andExpect(jsonPath("$[0].grupo.periodo").value("2026-01"))
                .andReturn();

        // Assert
        log.info("Resultado: listado incluye el horario del grupo 1, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // Actualizar un horario válido devuelve la respuesta actualizada.
    @Test
    void actualizar_datosValidos_retornaHorario() throws Exception {
        // Arrange
        when(servicio.actualizar(any(HorarioRequest.class), eq(1L))).thenReturn(horarioResponse());

        // Act + Assert
        MvcResult resultado = mockMvc.perform(put(ruta() + "/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestValido()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.horario").value("Lunes 08:00 - 10:00"))
                .andReturn();

        // Assert
        log.info("Resultado: horario 1 actualizado, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // El request de actualización también valida que la hora tenga formato HH:mm.
    @Test
    void actualizar_formatoHoraInvalido_retorna400() throws Exception {
        // Arrange
        String requestInvalido = comoJson(new HorarioRequest(1L, "Lunes", "08:0", "10:00"));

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
        log.info("Resultado: actualización rechazada por horaInicio con formato inválido, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // La validación del rango de horas al actualizar responde 400.
    @Test
    void actualizar_horaInicioMayorAHoraFin_retorna400() throws Exception {
        // Arrange
        when(servicio.actualizar(any(HorarioRequest.class), eq(1L)))
                .thenThrow(new DatoInvalidoException("La hora de fin debe ser posterior a la hora de inicio"));

        // Act + Assert
        MvcResult resultado = mockMvc.perform(put(ruta() + "/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(comoJson(new HorarioRequest(1L, "Lunes", "10:00", "08:00"))))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("La hora de fin debe ser posterior a la hora de inicio"))
                .andReturn();

        // Assert
        log.info("Resultado: actualización rechazada por rango de horas invertido, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // Un traslape al actualizar responde 409.
    @Test
    void actualizar_aulaOcupadaPorOtroGrupo_retorna409() throws Exception {
        // Arrange
        String detalle = "El aula ya está ocupada por otro grupo en ese horario y periodo";
        when(servicio.actualizar(any(HorarioRequest.class), eq(1L)))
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
        log.info("Resultado: actualización rechazada por aula ocupada, HTTP {}",
                resultado.getResponse().getStatus());
    }

    // Un horario existente se elimina con HTTP 204 y sin contenido.
    @Test
    void eliminar_horarioExistente_retorna204() throws Exception {
        // Arrange

        // Act + Assert
        MvcResult resultado = mockMvc.perform(delete(ruta() + "/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""))
                .andReturn();

        // Assert
        log.info("Resultado: horario 1 eliminado, HTTP {}",
                resultado.getResponse().getStatus());
    }

    private HorarioResponse horarioResponse() {
        return new HorarioResponse(
                1L,
                new DatosGrupo("Matemáticas I", "Laura Martínez Martínez", "Aula 101", "2026-01"),
                "Lunes 08:00 - 10:00");
    }
}
