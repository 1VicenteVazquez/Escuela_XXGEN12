package com.vicente.escuela.services.aulas;

import com.vicente.escuela.dto.aulas.AulaRequest;
import com.vicente.escuela.dto.aulas.AulaResponse;
import com.vicente.escuela.entities.Aula;
import com.vicente.escuela.exceptions.ConflictoException;
import com.vicente.escuela.exceptions.EntidadRelacionadaException;
import com.vicente.escuela.exceptions.RecursoNoEncontradoException;
import com.vicente.escuela.mappers.AulaMapper;
import com.vicente.escuela.repositories.AulaRepository;
import com.vicente.escuela.repositories.GrupoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AulaServiceTest {

    private static final Logger log = LoggerFactory.getLogger(AulaServiceTest.class);

    @Mock AulaMapper mapper;
    @Mock AulaRepository aulas;
    @Mock GrupoRepository grupos;
    @InjectMocks AulaServiceImpl service;

    // Verifica que registrar devuelva el aula creada y la guarde.
    @Test
    void registrar_datosValidos_registraAula() {
        // Arrange
        AulaRequest request = req();
        Aula aula = Aula.crear("Aula 101", 30);
        when(mapper.requestAEntidad(request)).thenReturn(aula);
        when(mapper.entidadAResponse(aula)).thenReturn(resp());

        // Act
        AulaResponse resultado = service.registrar(request);

        // Assert
        assertEquals(resp(), resultado);
        verify(aulas).saveAndFlush(aula);
        log.info("Resultado: aula registrada = {}, capacidad = {}", resultado.nombre(), resultado.capacidad());
    }

    // Verifica que un nombre duplicado cause conflicto y no se guarde.
    @Test
    void registrar_nombreDuplicado_lanzaConflictoException() {
        // Arrange
        when(aulas.existsByNombreIgnoreCase("Aula 101")).thenReturn(true);

        // Act + Assert
        assertThrows(ConflictoException.class, () -> service.registrar(req()));
        verify(aulas, never()).saveAndFlush(any(Aula.class));
        log.info("Resultado: registro rechazado porque el nombre Aula 101 ya existe");
    }

    // Verifica que listar devuelva las aulas encontradas.
    @Test
    void listar_conAulas_retornaLista() {
        // Arrange
        Aula aula = Aula.crear("Aula 101", 30);
        when(aulas.findAll()).thenReturn(List.of(aula));
        when(mapper.entidadAResponse(aula)).thenReturn(resp());

        // Act
        List<AulaResponse> resultado = service.listar();

        // Assert
        assertEquals(1, resultado.size());
        log.info("Resultado: listado de aulas contiene {} registro(s)", resultado.size());
    }

    // Verifica que un error del repositorio al listar se propague.
    @Test
    void listar_errorDeRepositorio_propagaExcepcion() {
        // Arrange
        when(aulas.findAll()).thenThrow(new RuntimeException("repositorio"));

        // Act + Assert
        assertThrows(RuntimeException.class, () -> service.listar());
        log.info("Resultado: el error del repositorio se propagó al listar aulas");
    }

    // Verifica que obtenerPorId devuelva el aula existente.
    @Test
    void obtenerPorId_aulaExistente_retornaAula() {
        // Arrange
        Aula aula = Aula.crear("Aula 101", 30);
        when(aulas.findById(1L)).thenReturn(Optional.of(aula));
        when(mapper.entidadAResponse(aula)).thenReturn(resp());

        // Act
        AulaResponse resultado = service.obtenerPorId(1L);

        // Assert
        assertEquals(resp(), resultado);
        log.info("Resultado: aula consultada = {}, capacidad = {}", resultado.nombre(), resultado.capacidad());
    }

    // Verifica que obtenerPorId rechace un identificador inexistente.
    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        when(aulas.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RecursoNoEncontradoException.class, () -> service.obtenerPorId(99L));
        log.info("Resultado: consulta rechazada; aula con ID 99 no encontrada");
    }

    // Verifica que el aula pueda conservar su nombre y cambiar capacidad.
    @Test
    void actualizar_mismoNombrePropio_noLanzaConflicto() {
        // Arrange
        Aula aula = Aula.crear("Aula 101", 30);
        when(aulas.findById(1L)).thenReturn(Optional.of(aula));
        when(mapper.entidadAResponse(aula)).thenReturn(resp());

        // Act
        service.actualizar(new AulaRequest("Aula 101", 25), 1L);

        // Assert
        assertEquals(25, aula.getCapacidad());
        verify(aulas).saveAndFlush(aula);
        log.info("Resultado: aula actualizada = {}, capacidad = {}", aula.getNombre(), aula.getCapacidad());
    }

    // Verifica que un nombre utilizado por otra aula cause conflicto.
    @Test
    void actualizar_nombreDeOtraAula_lanzaConflictoException() {
        // Arrange
        when(aulas.findById(1L)).thenReturn(Optional.of(Aula.crear("Aula 101", 30)));
        when(aulas.existsByNombreIgnoreCaseAndIdNot("Aula 202", 1L)).thenReturn(true);

        // Act + Assert
        assertThrows(ConflictoException.class,
                () -> service.actualizar(new AulaRequest("Aula 202", 30), 1L));
        verify(aulas, never()).saveAndFlush(any(Aula.class));
        log.info("Resultado: actualización rechazada porque Aula 202 pertenece a otra aula");
    }

    // Verifica que no se elimine un aula con grupos asociados.
    @Test
    void eliminar_conGrupos_lanzaEntidadRelacionadaException() {
        // Arrange
        Aula aula = Aula.crear("Aula 101", 30);
        when(aulas.findById(1L)).thenReturn(Optional.of(aula));
        when(grupos.existsByAulaId(1L)).thenReturn(true);

        // Act + Assert
        assertThrows(EntidadRelacionadaException.class, () -> service.eliminar(1L));
        verify(aulas, never()).delete(any(Aula.class));
        log.info("Resultado: eliminación rechazada; Aula 101 tiene grupos asociados");
    }

    // Verifica que se elimine un aula que no tiene grupos asociados.
    @Test
    void eliminar_sinGrupos_eliminaAula() {
        // Arrange
        Aula aula = Aula.crear("Aula 101", 30);
        when(aulas.findById(1L)).thenReturn(Optional.of(aula));
        when(grupos.existsByAulaId(1L)).thenReturn(false);

        // Act
        service.eliminar(1L);

        // Assert
        verify(aulas).delete(aula);
        log.info("Resultado: aula {} eliminada", aula.getNombre());
    }

    //-------------------------------------------------------------------
    private AulaRequest req() {
        return new AulaRequest("Aula 101", 30);
    }

    private AulaResponse resp() {
        return new AulaResponse(1L, "Aula 101", 30);
    }
}
