package com.vicente.escuela.mappers;

import com.vicente.escuela.dto.alumnos.AlumnoRequest;
import com.vicente.escuela.dto.alumnos.AlumnoResponse;
import com.vicente.escuela.dto.datos.DatosAlumno;
import com.vicente.escuela.dto.datos.DatosCalificacion;
import com.vicente.escuela.entities.Alumno;
import com.vicente.escuela.utils.StringCustomUtils;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AlumnoMapper {

    // Solo datos personales: email y matrícula los asigna el service después
    public Alumno requestAEntidad(AlumnoRequest request, String email, String matricula) {
        if (request == null) {
            return null;
        }

        Alumno alumno = Alumno.crear(
                request.nombre(),
                request.apellidoPaterno(),
                request.apellidoMaterno());
        alumno.asignarDatosAcademicos(email, matricula);
        return alumno;
    }

    public AlumnoResponse entidadAResponse(Alumno entidad) {

        return entidad == null
                ? null
                : new AlumnoResponse(
                entidad.getId(),
                entidad.obtenerNombreCompleto(),
                entidad.getEmail(),
                entidad.getMatricula(),
                StringCustomUtils.localDateAString(entidad.getFechaIngreso()),
                entidadADatosCalificacion(entidad),
                entidad.calcularPromedio());
    }

    private List<DatosCalificacion> entidadADatosCalificacion(Alumno entidad) {

        if (entidad == null || entidad.getInscripciones() == null || entidad.getInscripciones().isEmpty())
            return List.of();

        return entidad.getInscripciones().stream()
                .map(inscripcion -> new DatosCalificacion(
                        inscripcion.getGrupo().getCurso().getNombre(),
                        inscripcion.getGrupo().getPeriodo(),
                        inscripcion.getCalificacion() != null
                                ? inscripcion.getCalificacion().getCalificacion()
                                : null
                )).toList();
    }

    public DatosAlumno entidadADatosAlumno(Alumno alumno) {
        return alumno == null
                ? null
                : new DatosAlumno(
                alumno.obtenerNombreCompleto(),
                alumno.getMatricula(),
                alumno.getEmail(),
                StringCustomUtils.localDateAString(alumno.getFechaIngreso()));
    }
}
