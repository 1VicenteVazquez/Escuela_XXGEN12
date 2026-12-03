package com.vicente.escuela.services.inscripciones;


import com.vicente.escuela.dto.inscripciones.InscripcionRequest;
import com.vicente.escuela.dto.inscripciones.InscripcionResponse;
import com.vicente.escuela.entities.Alumno;
import com.vicente.escuela.entities.Grupo;
import com.vicente.escuela.entities.Inscripcion;
import com.vicente.escuela.exceptions.ConflictoException;
import com.vicente.escuela.exceptions.EntidadRelacionadaException;
import com.vicente.escuela.mappers.InscripcionMapper;
import com.vicente.escuela.repositories.AlumnoRepository;
import com.vicente.escuela.repositories.CalificacionRepository;
import com.vicente.escuela.repositories.GrupoRepository;
import com.vicente.escuela.repositories.InscripcionRepository;
import com.vicente.escuela.utils.ServiceUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class InscripcionServiceImpl implements InscripcionService {

    private final InscripcionRepository inscripcionRepository;
    private final AlumnoRepository alumnoRepository;
    private final GrupoRepository grupoRepository;
    private final CalificacionRepository calificacionRepository;
    private final InscripcionMapper inscripcionMapper;

    @Override
    @Transactional(readOnly = true)
    public List<InscripcionResponse> listar() {
        log.info("Listando todas las inscripciones");

        return inscripcionRepository.findAll().stream()
                .map(inscripcionMapper::entidadAResponse)
                .toList();
    }


    @Override
    @Transactional(readOnly = true)
    public InscripcionResponse obtenerPorId(Long id) {
        log.info("Obteniendo inscripción con id: {}", id);

        Inscripcion inscripcion = ServiceUtils.obtenerEntidadOExcepcion(
                inscripcionRepository, id, Inscripcion.class);

        return inscripcionMapper.entidadAResponse(inscripcion);
    }

    @Override
    public InscripcionResponse registrar(InscripcionRequest request) {
        log.info("Registrando inscripción de alumno {} al grupo {}",
                request.idAlumno(), request.idGrupo());
        Alumno alumno = ServiceUtils.obtenerEntidadOExcepcion(
                alumnoRepository, request.idAlumno(), Alumno.class) ;
        Grupo grupo = ServiceUtils.obtenerEntidadOExcepcion(
                grupoRepository, request.idGrupo(), Grupo.class);

        if (inscripcionRepository.existsByAlumnoIdAndGrupoId(
                request.idAlumno(), request.idGrupo())) {
            throw new ConflictoException(
                    "El alumno ya está inscrito en ese grupo");
        }

        Inscripcion inscripcion =
                inscripcionMapper.requestAEntidad(request, alumno, grupo);

        inscripcionRepository.saveAndFlush(inscripcion);

        log.info("Inscripción registrada con id: {}", inscripcion.getId());
        return inscripcionMapper.entidadAResponse(inscripcion);

    }


    @Override
    public InscripcionResponse actualizar(InscripcionRequest request, Long id) {
        log.info("Actualizando inscripción con id: {}", id);

        Inscripcion inscripcion = ServiceUtils.obtenerEntidadOExcepcion(
                inscripcionRepository, id, Inscripcion.class);

        Alumno alumno = ServiceUtils.obtenerEntidadOExcepcion(
                alumnoRepository, request.idAlumno(), Alumno.class);

        Grupo grupo = ServiceUtils.obtenerEntidadOExcepcion(
                grupoRepository, request.idGrupo(), Grupo.class);

        if (inscripcionRepository.existsByAlumnoIdAndGrupoIdAndIdNot(
                request.idAlumno(), request.idGrupo(), id)) {
            throw new ConflictoException(
                    "El alumno ya está inscrito en ese grupo");
        }

        inscripcion.actualizar(alumno, grupo);
        inscripcionRepository.saveAndFlush(inscripcion);

        return inscripcionMapper.entidadAResponse(inscripcion);
    }

    @Override
    public void eliminar(Long id) {
        Inscripcion inscripcion = ServiceUtils.obtenerEntidadOExcepcion(
                inscripcionRepository, id, Inscripcion.class);

        log.info("Eliminando inscripción con id: {}", id);

        if (calificacionRepository.existsByInscripcionId(id)) {
            throw new EntidadRelacionadaException(
                    "No se puede eliminar la inscripción porque tiene una calificación asociada");
        }

        inscripcionRepository.delete(inscripcion);
        inscripcionRepository.flush();

        log.info("Inscripción con id {} eliminada", id);
    }

}
