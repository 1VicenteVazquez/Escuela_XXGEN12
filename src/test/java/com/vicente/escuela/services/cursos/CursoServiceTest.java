package com.vicente.escuela.services.cursos;

import com.vicente.escuela.dto.cursos.CursoRequest;
import com.vicente.escuela.dto.cursos.CursoResponse;
import com.vicente.escuela.entities.Curso;
import com.vicente.escuela.exceptions.ConflictoException;
import com.vicente.escuela.exceptions.DatoInvalidoException;
import com.vicente.escuela.exceptions.EntidadRelacionadaException;
import com.vicente.escuela.exceptions.RecursoNoEncontradoException;
import com.vicente.escuela.mappers.CursoMapper;
import com.vicente.escuela.repositories.CursoRepository;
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

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CursoServiceTest {

    private static final Logger log = LoggerFactory.getLogger(CursoServiceTest.class);

    @Mock CursoMapper mapper;
    @Mock CursoRepository cursos;
    @Mock GrupoRepository grupos;
    @InjectMocks CursoServiceImpl service;

    // Verifica que registrar devuelva y guarde el curso válido.
    @Test
    void registrar_datosValidos_registraCurso() {
        // Arrange
        CursoRequest request = req();
        Curso curso = curso();
        when(cursos.existsByNombreIgnoreCase(request.nombre())).thenReturn(false);
        when(mapper.requestAEntidad(request)).thenReturn(curso);
        when(mapper.entidadAResponse(curso)).thenReturn(resp());

        // Act
        CursoResponse resultado = service.registrar(request);

        // Assert
        assertEquals(resp(), resultado);
        verify(cursos).saveAndFlush(curso);
        log.info("Resultado: curso registrado = {}, créditos = {}", resultado.nombre(), resultado.creditos());
    }

    // Verifica que registrar rechace un nombre duplicado y no guarde otro curso.
    @Test
    void registrar_nombreDuplicado_lanzaConflictoException() {
        // Arrange
        CursoRequest request = req();
        when(cursos.existsByNombreIgnoreCase(request.nombre())).thenReturn(true);

        // Act + Assert
        assertThrows(ConflictoException.class, () -> service.registrar(request));
        verify(cursos, never()).saveAndFlush(any(Curso.class));
        log.info("Resultado: registro rechazado porque el curso {} ya existe", request.nombre());
    }

    // Verifica que un request inválido no se guarde en el repositorio.
    @Test
    void registrar_datosInvalidos_noGuarda() {
        // Arrange
        CursoRequest request = new CursoRequest(" ", null, 6);
        when(mapper.requestAEntidad(request)).thenThrow(new DatoInvalidoException("Nombre requerido"));

        // Act + Assert
        assertThrows(DatoInvalidoException.class, () -> service.registrar(request));
        verify(cursos, never()).saveAndFlush(any(Curso.class));
        log.info("Resultado: registro rechazado por nombre vacío; no se guardó el curso");
    }

    // Verifica que listar devuelva todos los cursos encontrados.
    @Test
    void listar_conCursos_retornaLista() {
        // Arrange
        Curso curso = curso();
        when(cursos.findAll()).thenReturn(List.of(curso));
        when(mapper.entidadAResponse(curso)).thenReturn(resp());

        // Act
        List<CursoResponse> resultado = service.listar();

        // Assert
        assertEquals(1, resultado.size());
        log.info("Resultado: listado de cursos contiene {} registro(s)", resultado.size());
    }

    // Verifica que listar propague los errores del repositorio.
    @Test
    void listar_errorDeRepositorio_propagaExcepcion() {
        // Arrange
        when(cursos.findAll()).thenThrow(new RuntimeException("repositorio"));

        // Act + Assert
        assertThrows(RuntimeException.class, () -> service.listar());
        log.info("Resultado: el error del repositorio se propagó al listar cursos");
    }

    // Verifica que obtenerPorId devuelva el curso existente.
    @Test
    void obtenerPorId_cursoExistente_retornaCurso() {
        // Arrange
        Curso curso = curso();
        when(cursos.findById(1L)).thenReturn(Optional.of(curso));
        when(mapper.entidadAResponse(curso)).thenReturn(resp());

        // Act
        CursoResponse resultado = service.obtenerPorId(1L);

        // Assert
        assertEquals(resp(), resultado);
        log.info("Resultado: curso consultado = {}, créditos = {}", resultado.nombre(), resultado.creditos());
    }

    // Verifica que obtenerPorId rechace un identificador inexistente.
    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        when(cursos.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RecursoNoEncontradoException.class, () -> service.obtenerPorId(99L));
        log.info("Resultado: consulta rechazada; curso con ID 99 no encontrado");
    }

    // Verifica que actualizar cambie los datos del curso existente.
    @Test
    void actualizar_datosValidos_actualizaCurso() {
        // Arrange
        Curso curso = curso();
        CursoRequest request = new CursoRequest("Física I", "Mecánica", 8);
        when(cursos.findById(1L)).thenReturn(Optional.of(curso));
        when(mapper.entidadAResponse(curso)).thenReturn(resp());

        // Act
        service.actualizar(request, 1L);

        // Assert
        assertEquals("Física I", curso.getNombre());
        assertEquals("Mecánica", curso.getDescripcion());
        assertEquals(8, curso.getCreditos());
        verify(cursos).saveAndFlush(curso);
        log.info("Resultado: curso actualizado = {}, descripción = {}, créditos = {}",
                curso.getNombre(), curso.getDescripcion(), curso.getCreditos());
    }

    // Verifica que un curso pueda conservar su propio nombre sin conflicto.
    @Test
    void actualizar_mismoNombrePropio_noLanzaConflicto() {
        // Arrange
        Curso curso = curso();
        when(cursos.findById(1L)).thenReturn(Optional.of(curso));
        when(cursos.existsByNombreIgnoreCaseAndIdNot("Matemáticas I", 1L)).thenReturn(false);
        when(mapper.entidadAResponse(curso)).thenReturn(resp());

        // Act + Assert
        assertDoesNotThrow(() -> service.actualizar(req(), 1L));

        // Assert
        log.info("Resultado: se conservó el nombre propio del curso {}", curso.getNombre());
    }

    // Verifica que actualizar rechace el nombre usado por otro curso.
    @Test
    void actualizar_nombreDeOtroCurso_lanzaConflictoException() {
        // Arrange
        when(cursos.findById(1L)).thenReturn(Optional.of(curso()));
        when(cursos.existsByNombreIgnoreCaseAndIdNot("Física II", 1L)).thenReturn(true);
        CursoRequest request = new CursoRequest("Física II", null, 8);

        // Act + Assert
        assertThrows(ConflictoException.class, () -> service.actualizar(request, 1L));
        verify(cursos, never()).saveAndFlush(any(Curso.class));
        log.info("Resultado: actualización rechazada; Física II pertenece a otro curso");
    }

    // Verifica que un nombre vacío se rechace al actualizar.
    @Test
    void actualizar_nombreVacio_noGuarda() {
        // Arrange
        Curso curso = curso();
        when(cursos.findById(1L)).thenReturn(Optional.of(curso));

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> service.actualizar(new CursoRequest(" ", null, 8), 1L));
        verify(cursos, never()).saveAndFlush(any(Curso.class));
        log.info("Resultado: actualización rechazada por nombre vacío; no se guardó el curso");
    }

    // Verifica que se elimine un curso existente sin grupos relacionados.
    @Test
    void eliminar_sinGrupos_eliminaCurso() {
        // Arrange
        Curso curso = curso();
        when(cursos.findById(1L)).thenReturn(Optional.of(curso));

        // Act
        service.eliminar(1L);

        // Assert
        verify(cursos).delete(curso);
        log.info("Resultado: curso {} eliminado", curso.getNombre());
    }

    // Verifica que un curso con grupos relacionados no se elimine.
    @Test
    void eliminar_conGrupos_lanzaEntidadRelacionadaException() {
        // Arrange
        when(cursos.findById(1L)).thenReturn(Optional.of(curso()));
        when(grupos.existsByCurso_Id(1L)).thenReturn(true);

        // Act + Assert
        assertThrows(EntidadRelacionadaException.class, () -> service.eliminar(1L));
        verify(cursos, never()).delete(any(Curso.class));
        log.info("Resultado: eliminación rechazada; el curso tiene grupos asociados");
    }

    // Verifica que un curso inexistente no se elimine.
    @Test
    void eliminar_idInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        when(cursos.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RecursoNoEncontradoException.class, () -> service.eliminar(99L));
        verify(cursos, never()).delete(any(Curso.class));
        log.info("Resultado: eliminación rechazada; curso con ID 99 no encontrado");
    }


    //-------------------------------------------------------------------
    private Curso curso() {
        return Curso.crear("Matemáticas I", null, 6);
    }

    private CursoRequest req() {
        return new CursoRequest("Matemáticas I", null, 6);
    }

    private CursoResponse resp() {
        return new CursoResponse(1L, "Matemáticas I", null, 6);
    }
}
