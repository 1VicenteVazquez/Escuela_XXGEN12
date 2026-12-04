package com.vicente.escuela.services.alumnos;

import com.vicente.escuela.dto.alumnos.*;
import com.vicente.escuela.entities.Alumno;
import com.vicente.escuela.exceptions.*;
import com.vicente.escuela.mappers.AlumnoMapper;
import com.vicente.escuela.repositories.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.math.BigDecimal;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AlumnoServiceTest {
    private static final Logger log = LoggerFactory.getLogger(AlumnoServiceTest.class);

    @Mock AlumnoRepository alumnos;
    @Mock InscripcionRepository inscripciones;
    @Mock AlumnoMapper mapper;
    @InjectMocks AlumnoServiceImpl service;

    // Comprueba que el servicio solicite correo y matrícula y guarde la entidad creada.
    @Test void registrar_datosValidos_generaMatriculaYEmail() {
        // Arrange
        AlumnoRequest req = new AlumnoRequest("Carlos", "Pérez", "López");
        Alumno a = Alumno.crear(
                "Carlos",
                "Pérez",
                "López");
        when(alumnos.generarEmail("Carlos",
                "Pérez",
                "López")).thenReturn("carlos@alumnos.com");
        when(alumnos.generarMatricula("Carlos",
                "Pérez",
                "López")).thenReturn("A202500001");
        when(mapper.requestAEntidad(req,
                "carlos@alumnos.com",
                "A202500001")).thenReturn(a);
        when(mapper.entidadAResponse(a)).thenReturn(response());

        // Act
        AlumnoResponse resultado = service.registrar(req);

        // Assert
        assertEquals(response(), resultado);
        verify(alumnos).generarEmail("Carlos", "Pérez", "López");
        verify(alumnos).generarMatricula("Carlos", "Pérez", "López");
        verify(alumnos).saveAndFlush(a);
        log.info("Resultado: alumno registrado {}, email = {}, matrícula = {}",
                resultado.nombre(), resultado.email(), resultado.matricula());
    }


    // Si la entidad rechaza el request, no se debe guardar un alumno parcial.
    @Test void registrar_nombreVacio_lanzaDatoInvalidoException() {
        // Arrange
        AlumnoRequest r = new AlumnoRequest(
                " ",
                "Pérez",
                "López");

        // Delegar al mapper real permite que la entidad aplique su validación de dominio.
        when(mapper.requestAEntidad(r, null, null)).thenAnswer(call ->
                new AlumnoMapper().requestAEntidad(r, null, null));

        // Act + Assert
        assertThrows(DatoInvalidoException.class, () -> service.registrar(r));
        verify(alumnos, never()).saveAndFlush(any(Alumno.class));
        log.info("Resultado: registro rechazado por nombre vacío; no se guardó el alumno");
    }


    // Comprueba consulta por ID y retorno del response con datos del alumno.
    @Test void obtenerPorId_alumnoExistente_retornaAlumnoConPromedio() {
        // Arrange
        Alumno a = alumnoConCalificaciones(); when(alumnos.findById(1L)).thenReturn(Optional.of(a));
        when(mapper.entidadAResponse(a)).thenAnswer(call -> new com.vicente.escuela.mappers.AlumnoMapper().entidadAResponse(a));

        // Act
        AlumnoResponse resultado = service.obtenerPorId(1L);

        // Assert
        assertEquals(new BigDecimal("9.00"), resultado.promedio());
        log.info("Resultado: promedio consultado para {} = {}", resultado.nombre(), resultado.promedio());
    }


    // Sin notas, el mapper de dominio debe exponer promedio cero.
    @Test void obtenerPorId_sinCalificaciones_retornaPromedioCero() {
        // Arrange
        Alumno a = alumno(); when(alumnos.findById(1L)).thenReturn(Optional.of(a));
        when(mapper.entidadAResponse(a)).thenAnswer(call -> new com.vicente.escuela.mappers.AlumnoMapper().entidadAResponse(a));

        // Act
        AlumnoResponse resultado = service.obtenerPorId(1L);

        // Assert
        assertEquals(BigDecimal.ZERO, resultado.promedio());
        log.info("Resultado: promedio de {} sin calificaciones = {}", resultado.nombre(), resultado.promedio());
    }


    // Las inscripciones sin nota y las calificaciones nulas no afectan el promedio.
    @Test void obtenerPorId_conCalificacionesNulas_ignoraNulosEnPromedio() {
        // Arrange
        Alumno a = alumnoConCalificaciones(); when(alumnos.findById(1L)).thenReturn(Optional.of(a));
        when(mapper.entidadAResponse(a)).thenAnswer(call -> new com.vicente.escuela.mappers.AlumnoMapper().entidadAResponse(a));

        // Act
        AlumnoResponse resultado = service.obtenerPorId(1L);

        // Assert
        assertEquals(new BigDecimal("9.00"), resultado.promedio());
        log.info("Resultado: promedio ignorando calificaciones nulas = {}", resultado.promedio());
    }


    // 404 al consultar un ID inexistente, sin intentar guardar.
    @Test void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        when(alumnos.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RecursoNoEncontradoException.class, () -> service.obtenerPorId(99L));
        verify(alumnos, never()).saveAndFlush(any(Alumno.class));
        log.info("Resultado: consulta rechazada; alumno con ID 99 no encontrado");
    }


    // Comprueba que el listado mapee cada entidad y propague los errores de persistencia.
    @Test void listar_conAlumnos_retornaLista() {
        // Arrange
        Alumno a = alumno(); when(alumnos.findAll()).thenReturn(List.of(a));
        when(mapper.entidadAResponse(a)).thenReturn(response());

        // Act
        List<AlumnoResponse> resultado = service.listar();

        // Assert
        assertEquals(1, resultado.size());
        log.info("Resultado: listado de alumnos contiene {} registro(s)", resultado.size());
    }


    // El fallo del repositorio se propaga para que el handler HTTP lo traduzca a 500.
    @Test void listar_errorDeRepositorio_propagaExcepcion() {
        // Arrange
        when(alumnos.findAll()).thenThrow(new RuntimeException("repositorio"));

        // Act + Assert
        assertThrows(RuntimeException.class, () -> service.listar());
        log.info("Resultado: el error del repositorio se propagó al listar alumnos");
    }


    // Al cambiar datos personales se regeneran los datos académicos antes del guardado.
    @Test void actualizar_cambiaNombre_regeneraMatriculaYEmail() {
        // Arrange
        Alumno a = alumno(); AlumnoRequest req = new AlumnoRequest("Luis", "Díaz", "Ruiz");
        when(alumnos.findById(1L)).thenReturn(Optional.of(a));
        when(alumnos.generarEmail(
                "Luis",
                "Díaz",
                "Ruiz")).thenReturn("luis@alumnos.com");
        when(alumnos.generarMatricula(
                "Luis",
                "Díaz",
                "Ruiz")).thenReturn("A202500002");
        when(mapper.entidadAResponse(a)).thenReturn(response());
        // Act
        service.actualizar(req, 1L);

        // Assert
        assertEquals("A202500002", a.getMatricula());
        assertEquals("luis@alumnos.com", a.getEmail());
        verify(alumnos).saveAndFlush(a);
        log.info("Resultado: alumno actualizado; email = {}, matrícula = {}", a.getEmail(), a.getMatricula());
    }


    // Un cambio solo en apellido materno también obliga a regenerar correo y matrícula.
    @Test void actualizar_cambiaSoloApellidoMaterno_regeneraMatriculaYEmail() {
        // Arrange
        Alumno a = alumno(); AlumnoRequest req = new AlumnoRequest(
                "Carla",
                "López",
                "Ruiz");
        when(alumnos.findById(1L)).thenReturn(Optional.of(a));
        when(alumnos.generarEmail(
                "Carla",
                "López",
                "Ruiz")).thenReturn("carla.ruiz@alumnos.com");
        when(alumnos.generarMatricula(
                "Carla",
                "López",
                "Ruiz")).thenReturn("A202500002");
        when(mapper.entidadAResponse(a)).thenReturn(response());
        // Act
        service.actualizar(req, 1L);

        // Assert
        assertEquals("A202500002", a.getMatricula());
        assertEquals("carla.ruiz@alumnos.com", a.getEmail());
        verify(alumnos).saveAndFlush(a);
        log.info("Resultado: apellido actualizado; email = {}, matrícula = {}", a.getEmail(), a.getMatricula());
    }



    // Si no cambian los datos personales, no se consulta generación ni se escribe en BD.
    @Test void actualizar_sinCambiosEnDatos_noRegeneraNiGuarda() {
        // Arrange
        Alumno a = alumno(); AlumnoRequest req = new AlumnoRequest("Carla", "López", "Díaz");
        when(alumnos.findById(1L)).thenReturn(Optional.of(a));
        when(mapper.entidadAResponse(a)).thenReturn(response());
        // Act
        service.actualizar(req, 1L);

        // Assert
        verify(alumnos, never()).generarEmail(any(), any(), any());
        verify(alumnos, never()).generarMatricula(any(), any(), any());
        verify(alumnos, never()).saveAndFlush(any(Alumno.class));
        log.info("Resultado: datos sin cambios; se conservaron email = {} y matrícula = {}",
                a.getEmail(), a.getMatricula());
    }


    // Un ID inválido en actualización debe fallar antes de generar datos o guardar.
    @Test void actualizar_idInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        when(alumnos.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RecursoNoEncontradoException.class,
                () -> service.actualizar(new AlumnoRequest(
                        "Luis",
                        "Díaz",
                        "Ruiz"), 99L));
        verify(alumnos, never()).saveAndFlush(any(Alumno.class));
        log.info("Resultado: actualización rechazada; alumno con ID 99 no encontrado");
    }


    // Evita eliminar alumnos con hijos y confirma el borrado cuando no hay inscripciones.
    @Test void eliminar_conInscripciones_lanzaEntidadRelacionadaException() {
        // Arrange
        Alumno a = alumno(); when(alumnos.findById(1L)).thenReturn(Optional.of(a));
        when(inscripciones.existsByAlumnoId(1L)).thenReturn(true);

        // Act + Assert
        assertThrows(EntidadRelacionadaException.class, () -> service.eliminar(1L));
        verify(alumnos, never()).delete(any(Alumno.class));
        log.info("Resultado: eliminación rechazada; el alumno tiene inscripciones");
    }


    // El alumno sin inscripciones asociadas puede eliminarse y completar el flush.
    @Test void eliminar_sinInscripciones_eliminaAlumno() {
        // Arrange
        Alumno a = alumno(); when(alumnos.findById(1L)).thenReturn(Optional.of(a));
        when(inscripciones.existsByAlumnoId(1L)).thenReturn(false);

        // Act
        service.eliminar(1L);

        // Assert
        verify(alumnos).delete(a);
        log.info("Resultado: alumno {} eliminado sin inscripciones", a.obtenerNombreCompleto());
    }

    //-------------------------------------------------------------------
    private Alumno alumno() { Alumno a = Alumno.crear("Carla", "López", "Díaz"); a.asignarDatosAcademicos("carla@alumnos.com", "A202500001"); return a; }

    private Alumno alumnoConCalificaciones() {
        Alumno a = alumno();
        com.vicente.escuela.entities.Grupo grupo = com.vicente.escuela.entities.Grupo.builder()
                .curso(com.vicente.escuela.entities.Curso.builder().nombre("Álgebra").build())
                .periodo("2026-01").build();

        a = Alumno.builder().id(1L).nombre(a.getNombre()).apellidoPaterno(a.getApellidoPaterno())
                .apellidoMaterno(a.getApellidoMaterno()).email(a.getEmail()).matricula(a.getMatricula())
                .fechaIngreso(a.getFechaIngreso()).inscripciones(List.of(
                        com.vicente.escuela.entities.Inscripcion.builder().grupo(grupo).build(),
                        com.vicente.escuela.entities.Inscripcion.builder().grupo(grupo).calificacion(
                                com.vicente.escuela.entities.Calificacion.builder().build()).build(),
                        com.vicente.escuela.entities.Inscripcion.builder().grupo(grupo).calificacion(
                                com.vicente.escuela.entities.Calificacion.builder().calificacion(new BigDecimal("8.0")).build()).build(),
                        com.vicente.escuela.entities.Inscripcion.builder().grupo(grupo).calificacion(
                                com.vicente.escuela.entities.Calificacion.builder().calificacion(new BigDecimal("10.0")).build()).build())).build();
        return a;
    }
    private AlumnoResponse response() { return new AlumnoResponse(1L, "Carlos Pérez López", "carlos@alumnos.com", "A202500001", "03/12/2026", List.of(), BigDecimal.ZERO); }
}
