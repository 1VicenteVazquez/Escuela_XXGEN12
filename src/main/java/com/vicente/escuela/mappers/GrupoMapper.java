package com.vicente.escuela.mappers;

import com.vicente.escuela.dto.datos.DatosGrupo;
import com.vicente.escuela.dto.grupos.GrupoRequest;
import com.vicente.escuela.dto.grupos.GrupoResponse;
import com.vicente.escuela.entities.Aula;
import com.vicente.escuela.entities.Curso;
import com.vicente.escuela.entities.Grupo;
import com.vicente.escuela.entities.Maestro;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
public class GrupoMapper {

    private final CursoMapper cursoMapper;
    private final MaestroMapper maestroMapper;
    private final AulaMapper aulaMapper;

    // Curso, maestro y aula llegan ya buscados por el service (404 si no existían)
    public Grupo requestAEntidad(GrupoRequest request, Curso curso, Maestro maestro, Aula aula) {
        return request == null
                ? null
                : Grupo.crear(request.periodo(), curso, maestro, aula);
    }

    public GrupoResponse entidadAResponse(Grupo grupo) {
        return grupo == null
                ? null
                : new GrupoResponse(
                grupo.getId(),
                cursoMapper.entidadADatosCurso(grupo.getCurso()),
                maestroMapper.entidadADatosMaestro(grupo.getMaestro()),
                aulaMapper.entidadADatosAula(grupo.getAula()),
                grupo.getHorarios()
                        .stream()
                        .map(horario -> horario.descripcionHorario()).toList(),
                grupo.getPeriodo());
    }

    // Resumen en texto plano, para HorarioResponse e Inscripciones
    public DatosGrupo entidadADatosGrupo(Grupo grupo) {
        return grupo == null
                ? null
                : new DatosGrupo(
                    grupo.getCurso().getNombre(),
                    grupo.getMaestro().obtenerNombreCompleto(),
                    grupo.getAula().getNombre(),
                    grupo.getPeriodo());
    }
}
