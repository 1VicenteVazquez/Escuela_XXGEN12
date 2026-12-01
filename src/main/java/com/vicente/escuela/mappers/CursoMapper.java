package com.vicente.escuela.mappers;

import com.vicente.escuela.dto.alumnos.AlumnoRequest;
import com.vicente.escuela.dto.cursos.CursoRequest;
import com.vicente.escuela.dto.cursos.CursoResponse;
import com.vicente.escuela.dto.datos.DatosCurso;
import com.vicente.escuela.entities.Curso;
import org.springframework.stereotype.Component;

@Component
public class CursoMapper implements CommonMapper<CursoRequest, CursoResponse, Curso> {

    @Override
    public Curso requestAEntidad(AlumnoRequest request, String s, String string) {
        return request == null
                ? null
                : Curso.crear(request.nombre(), request.descripcion(), request.creditos());
    }

    @Override
    public CursoResponse entidadAResponse(Curso curso) {
        return curso == null
                ? null
                : new CursoResponse(
                curso.getId(),
                curso.getNombre(),
                curso.getDescripcion(),
                curso.getCreditos());
    }

    // Resumen sin id, para anidar en MaestroResponse y GrupoResponse
    public DatosCurso entidadADatosCurso(Curso curso) {
        return curso == null
                ? null
                : new DatosCurso(
                curso.getNombre(),
                curso.getDescripcion(),
                curso.getCreditos());
    }
}
