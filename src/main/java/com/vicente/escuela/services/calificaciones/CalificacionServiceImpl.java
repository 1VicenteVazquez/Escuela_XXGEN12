package com.vicente.escuela.services.calificaciones;


import com.vicente.escuela.dto.calificaciones.CalificacionRequest;
import com.vicente.escuela.dto.calificaciones.CalificacionResponse;
import com.vicente.escuela.entities.Calificacion;

import com.vicente.escuela.entities.Inscripcion;
import com.vicente.escuela.exceptions.ConflictoException;
import com.vicente.escuela.mappers.CalificacionMapper;
import com.vicente.escuela.repositories.CalificacionRepository;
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
public class CalificacionServiceImpl implements  CalificacionService {

    private final CalificacionRepository calificacionRepository;
    private final CalificacionMapper calificacionMapper;
    private final InscripcionRepository inscripcionRepository;

    @Override
    @Transactional(readOnly = true)
    public List<CalificacionResponse> listar() {
        return calificacionRepository.findAll().stream()
                .map(calificacionMapper::entidadAResponse)
                .toList();
    }

    @Override
    @Transactional
    public CalificacionResponse obtenerPorId(Long id) {
        log.info("Obteniendo Calificaciones con id: {}", id);

        Calificacion calificacion = obtenerCalificacion(id);
        return calificacionMapper.entidadAResponse(calificacion);

    }



    @Override
    public CalificacionResponse registrar(CalificacionRequest request) {
        log.info("Registrando calificación para la inscripción {}",
                request.idInscripcion());

        Inscripcion inscripcion = ServiceUtils.obtenerEntidadOExcepcion(
                inscripcionRepository,
                request.idInscripcion(),
                Inscripcion.class);

        if (calificacionRepository.existsByInscripcionId(request.idInscripcion())) {
            throw new ConflictoException(
                    "La inscripción ya tiene una calificación registrada");
        }

        Calificacion calificacion = calificacionMapper.requestAEntidad(request, inscripcion);
        calificacionRepository.saveAndFlush(calificacion);

        log.info("Calificación registrada con id: {}", calificacion.getId());
        return calificacionMapper.entidadAResponse(calificacion);
    }



    @Override
    public CalificacionResponse actualizar(CalificacionRequest request, Long id) {
        Calificacion calificacion = obtenerCalificacion(id);

        Inscripcion inscripcion = ServiceUtils.obtenerEntidadOExcepcion(
                inscripcionRepository,
                request.idInscripcion(),
                Inscripcion.class);

        if (calificacionRepository.existsByInscripcion_IdAndIdNot(
                request.idInscripcion(), id)){
            throw new ConflictoException("La inscripcion ya tiene otra caolufacaion asignada");
        }

        calificacion.actualizar(inscripcion, request.calificacion());
        calificacionRepository.saveAndFlush(calificacion);

        log.info("Calificacion con id {} actualizaada ", id);
        return calificacionMapper.entidadAResponse(calificacion);
    }

    @Override
    public void eliminar(Long id) {
        Calificacion calificacion = obtenerCalificacion(id);

        log.info("Eliminando Calificacion con el id: {}", id);

        calificacionRepository.delete(calificacion);
        calificacionRepository.flush();

        log.info("Calificacion {} eliminado", calificacion);

    }

    private Calificacion obtenerCalificacion(Long id) {
        return ServiceUtils.obtenerEntidadOExcepcion(
                calificacionRepository, id, Calificacion.class);
    }

}
