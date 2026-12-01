package com.vicente.escuela.mappers;

import com.vicente.escuela.dto.calificaciones.CalificacionRequest;
import com.vicente.escuela.dto.calificaciones.CalificacionResponse;
import com.vicente.escuela.entities.Calificacion;
import com.vicente.escuela.entities.Inscripcion;
import com.vicente.escuela.utils.StringCustomUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CalificacionMapper {

    private final InscripcionMapper inscripcionMapper;

    // La inscripción llega ya buscada por el service (404 si no existía)
    public Calificacion requestAEntidad(CalificacionRequest request, Inscripcion inscripcion) {
        return request == null
                ? null
                : Calificacion.crear(inscripcion, request.calificacion());
    }

    public CalificacionResponse entidadAResponse(Calificacion calificacion) {
        return calificacion == null
                ? null
                : new CalificacionResponse(
                calificacion.getId(),
                inscripcionMapper.entidadADatosInscripcion(calificacion.getInscripcion()),
                calificacion.getCalificacion(),
                StringCustomUtils.localDateString(calificacion.getFechaRegistro()));
    }
}
