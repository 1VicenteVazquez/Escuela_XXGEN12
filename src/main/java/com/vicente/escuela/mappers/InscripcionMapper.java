package com.vicente.escuela.mappers;

import com.vicente.escuela.dto.datos.DatosInscripcion;
import com.vicente.escuela.dto.inscripciones.InscripcionResponse;
import com.vicente.escuela.entities.Alumno;
import com.vicente.escuela.entities.Grupo;
import com.vicente.escuela.entities.Inscripcion;
import com.vicente.escuela.dto.inscripciones.InscripcionRequest;
import com.vicente.escuela.utils.StringCustomUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
public class InscripcionMapper {

    private final AlumnoMapper alumnoMapper;
    private final GrupoMapper grupoMapper;

    // El request solo trae IDs: el service ya resolvió alumno y grupo
    public Inscripcion requestAEntidad(InscripcionRequest request, Alumno alumno, Grupo grupo) {
        return request == null ? null : Inscripcion.crear(alumno, grupo);
    }

    public InscripcionResponse entidadAResponse(Inscripcion inscripcion) {
        return inscripcion == null
                ? null
                : new InscripcionResponse(
                inscripcion.getId(),
                alumnoMapper.entidadADatosAlumno(inscripcion.getAlumno()),
                grupoMapper.entidadADatosGrupo(inscripcion.getGrupo()),
                inscripcion.getCalificacion() == null
                        ? null
                        : inscripcion.getCalificacion().getCalificacion(),
                StringCustomUtils.localDateString(inscripcion.getFechaInscripcion()));
    }

    public DatosInscripcion entidadADatosInscripcion(Inscripcion inscripcion) {
        return inscripcion == null
                ? null
                : new DatosInscripcion(
                alumnoMapper.entidadADatosAlumno(inscripcion.getAlumno()),
                grupoMapper.entidadADatosGrupo(inscripcion.getGrupo()),
                StringCustomUtils.localDateString(inscripcion.getFechaInscripcion()));
    }
}
