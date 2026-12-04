package com.vicente.escuela.services.maestros;

import com.vicente.escuela.dto.datos.DatosCurso;
import com.vicente.escuela.dto.maestros.MaestroRequest;
import com.vicente.escuela.dto.maestros.MaestroResponse;
import com.vicente.escuela.entities.Maestro;
import com.vicente.escuela.exceptions.ConflictoException;
import com.vicente.escuela.exceptions.EntidadRelacionadaException;
import com.vicente.escuela.exceptions.RecursoNoEncontradoException;
import com.vicente.escuela.mappers.MaestroMapper;
import com.vicente.escuela.repositories.GrupoRepository;
import com.vicente.escuela.repositories.MaestroRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MaestroServiceTest {

    private static final Logger log = LoggerFactory.getLogger(MaestroServiceTest.class);

    @Mock MaestroRepository maestros;
    @Mock GrupoRepository grupos;
    @Mock MaestroMapper mapper;
    @InjectMocks MaestroServiceImpl service;

    // Verifica que registrar devuelva el maestro creado y lo guarde.
    @Test
    void registrar_datosValidos_registraMaestro() {
        // Arrange
        MaestroRequest request = req();
        Maestro maestro = maestro();
        MaestroResponse respuesta = response();
        when(mapper.requestAEntidad(request)).thenReturn(maestro);
        when(mapper.entidadAResponse(maestro)).thenReturn(respuesta);

        // Act
        MaestroResponse resultado = service.registrar(request);

        // Assert
        assertEquals(respuesta, resultado);
        verify(maestros).saveAndFlush(maestro);
        log.info("Resultado: maestro registrado = {}, email = {}, teléfono = {}",
                resultado.nombre(), resultado.email(), resultado.telefono());
    }

    // Verifica que registrar rechace un email que ya pertenece a otro maestro.
    @Test
    void registrar_emailDuplicado_lanzaConflictoException() {
        // Arrange
        when(maestros.existsByEmailIgnoreCase("ana@escuela.com")).thenReturn(true);

        // Act + Assert
        assertThrows(ConflictoException.class, () -> service.registrar(req()));
        verify(maestros, never()).saveAndFlush(any(Maestro.class));
        log.info("Resultado: registro rechazado; el email ana@escuela.com ya existe");
    }

    // Verifica que registrar rechace un teléfono que ya pertenece a otro maestro.
    @Test
    void registrar_telefonoDuplicado_lanzaConflictoException() {
        // Arrange
        when(maestros.existsByTelefono("5512345678")).thenReturn(true);

        // Act + Assert
        assertThrows(ConflictoException.class, () -> service.registrar(req()));
        verify(maestros, never()).saveAndFlush(any(Maestro.class));
        log.info("Resultado: registro rechazado; el teléfono 5512345678 ya existe");
    }

    // Verifica que listar devuelva los maestros encontrados.
    @Test
    void listar_conMaestros_retornaLista() {
        // Arrange
        Maestro maestro = maestro();
        when(maestros.findAll()).thenReturn(List.of(maestro));
        when(mapper.entidadAResponse(maestro)).thenReturn(response());

        // Act
        List<MaestroResponse> resultado = service.listar();

        // Assert
        assertEquals(1, resultado.size());
        log.info("Resultado: listado de maestros contiene {} registro(s)", resultado.size());
    }

    // Verifica que listar propague los errores del repositorio.
    @Test
    void listar_errorDeRepositorio_propagaExcepcion() {
        // Arrange
        when(maestros.findAll()).thenThrow(new RuntimeException("repositorio"));

        // Act + Assert
        assertThrows(RuntimeException.class, () -> service.listar());
        log.info("Resultado: el error del repositorio se propagó al listar maestros");
    }

    // Verifica que obtenerPorId devuelva al maestro con los cursos del response.
    @Test
    void obtenerPorId_maestroExistente_retornaMaestroConCursos() {
        // Arrange
        Maestro maestro = maestro();
        MaestroResponse respuesta = response();
        when(maestros.findById(1L)).thenReturn(Optional.of(maestro));
        when(mapper.entidadAResponse(maestro)).thenReturn(respuesta);

        // Act
        MaestroResponse resultado = service.obtenerPorId(1L);

        // Assert
        assertEquals(respuesta, resultado);
        assertEquals("Matemáticas I", resultado.cursos().get(0).nombre());
        log.info("Resultado: maestro {} consultado con curso {}",
                resultado.nombre(), resultado.cursos().get(0).nombre());
    }

    // Verifica que obtenerPorId rechace un maestro inexistente.
    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        when(maestros.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RecursoNoEncontradoException.class, () -> service.obtenerPorId(99L));
        log.info("Resultado: consulta rechazada; maestro con ID 99 no encontrado");
    }

    // Verifica que un maestro conserve su email y teléfono sin generar conflicto.
    @Test
    void actualizar_mismoEmailYTelefonoPropios_noLanzaConflicto() {
        // Arrange
        Maestro maestro = maestro();
        when(maestros.findById(1L)).thenReturn(Optional.of(maestro));
        when(mapper.entidadAResponse(maestro)).thenReturn(response());

        // Act + Assert
        assertDoesNotThrow(() -> service.actualizar(req(), 1L));

        // Assert
        verify(maestros).existsByEmailIgnoreCaseAndIdNot("ana@escuela.com", 1L);
        verify(maestros).existsByTelefonoAndIdNot("5512345678", 1L);
        log.info("Resultado: actualización aceptada; se conservaron email {} y teléfono {}",
                maestro.getEmail(), maestro.getTelefono());
    }

    // Verifica que actualizar rechace el email asignado a otro maestro.
    @Test
    void actualizar_emailDeOtroMaestro_lanzaConflictoException() {
        // Arrange
        when(maestros.findById(1L)).thenReturn(Optional.of(maestro()));
        when(maestros.existsByEmailIgnoreCaseAndIdNot("ana@escuela.com", 1L)).thenReturn(true);

        // Act + Assert
        assertThrows(ConflictoException.class, () -> service.actualizar(req(), 1L));
        verify(maestros, never()).saveAndFlush(any(Maestro.class));
        log.info("Resultado: actualización rechazada; el email ana@escuela.com pertenece a otro maestro");
    }

    // Verifica que un maestro con grupos asignados no se elimine.
    @Test
    void eliminar_conGrupos_lanzaEntidadRelacionadaException() {
        // Arrange
        when(maestros.findById(1L)).thenReturn(Optional.of(maestro()));
        when(grupos.existsByMaestroId(1L)).thenReturn(true);

        // Act + Assert
        assertThrows(EntidadRelacionadaException.class, () -> service.eliminar(1L));
        verify(maestros, never()).delete(any(Maestro.class));
        log.info("Resultado: eliminación rechazada; el maestro tiene grupos asignados");
    }

    // Verifica que se elimine un maestro que no tiene grupos asignados.
    @Test
    void eliminar_sinGrupos_eliminaMaestro() {
        // Arrange
        Maestro maestro = maestro();
        when(maestros.findById(1L)).thenReturn(Optional.of(maestro));
        when(grupos.existsByMaestroId(1L)).thenReturn(false);

        // Act
        service.eliminar(1L);

        // Assert
        verify(maestros).delete(maestro);
        log.info("Resultado: maestro {} eliminado sin grupos asignados", maestro.obtenerNombreCompleto());
    }


    //-------------------------------------------------------------------
    private MaestroRequest req() {
        return new MaestroRequest("Ana", "Pérez", "López", "ana@escuela.com", "5512345678");
    }

    private Maestro maestro() {
        return Maestro.crear("Ana", "Pérez", "López", "ana@escuela.com", "5512345678");
    }

    private MaestroResponse response() {
        return new MaestroResponse(1L, "Ana Pérez López", "ana@escuela.com", "5512345678",
                List.of(new DatosCurso("Matemáticas I", "Fundamentos", 6)));
    }
}
