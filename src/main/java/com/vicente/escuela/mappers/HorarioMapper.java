package com.vicente.escuela.mappers;

import com.vicente.escuela.dto.horarios.HorarioRequest;
import com.vicente.escuela.dto.horarios.HorarioResponse;
import com.vicente.escuela.entities.Grupo;
import com.vicente.escuela.entities.Horario;
import com.vicente.escuela.enums.DiaSemana;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class HorarioMapper {

    private final GrupoMapper grupoMapper;

    // El grupo y el día (ya convertido a enum) llegan resueltos por el service
    public Horario requestAEntidad(HorarioRequest request, Grupo grupo, DiaSemana dia) {
        return request == null
                ? null
                : Horario.crear(
                        grupo,
                        dia,
                        request.horaInicio(),
                        request.horaFin());
    }

    public HorarioResponse entidadAResponse(Horario horario) {
        return horario == null
                ? null
                : new HorarioResponse(
                horario.getId(),
                grupoMapper.entidadADatosGrupo(horario.getGrupo()),
                horario.descripcionHorario());
    }
}
