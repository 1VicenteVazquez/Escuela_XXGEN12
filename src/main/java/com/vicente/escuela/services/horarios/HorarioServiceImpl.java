package com.vicente.escuela.services.horarios;

import com.vicente.escuela.dto.horarios.HorarioRequest;
import com.vicente.escuela.dto.horarios.HorarioResponse;
import com.vicente.escuela.entities.Grupo;
import com.vicente.escuela.entities.Horario;
import com.vicente.escuela.enums.DiaSemana;
import com.vicente.escuela.exceptions.ConflictoException;
import com.vicente.escuela.mappers.HorarioMapper;
import com.vicente.escuela.repositories.GrupoRepository;
import com.vicente.escuela.repositories.HorarioRepository;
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
public class HorarioServiceImpl implements HorarioService {

    private final HorarioRepository horarioRepository;
    private final GrupoRepository grupoRepository;
    private final HorarioMapper horarioMapper;

    @Override
    @Transactional(readOnly = true)
    public List<HorarioResponse> listar() {
        log.info("Listando todos los horarios");

        return horarioRepository.findAll().stream()
                .map(horarioMapper::entidadAResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public HorarioResponse obtenerPorId(Long id) {
        log.info("Obteniendo horario con id: {}", id);

        Horario horario = obtenerHorario(id);
        return horarioMapper.entidadAResponse(horario);
    }

    @Override
    public HorarioResponse registrar(HorarioRequest request) {
        log.info("Registrando horario para el grupo {}", request.idGrupo());

        Grupo grupo = obtenerGrupo(request.idGrupo());
        DiaSemana dia = DiaSemana.obtenerDiaSemanaPorDescripcion(request.dia());

        Horario horario = horarioMapper.requestAEntidad(request, grupo, dia);

        validarSinTraslapes(horario, null);

        horarioRepository.saveAndFlush(horario);

        log.info("Horario registrado con id: {}", horario.getId());
        return horarioMapper.entidadAResponse(horario);
    }

    @Override
    public HorarioResponse actualizar(HorarioRequest request, Long id) {
        log.info("Actualizando horario con id: {}", id);

        Horario horarioExistente = obtenerHorario(id);
        Grupo grupo = obtenerGrupo(request.idGrupo());
        DiaSemana dia = DiaSemana.obtenerDiaSemanaPorDescripcion(request.dia());

        Horario horarioPropuesto =
                horarioMapper.requestAEntidad(request, grupo, dia);

        validarSinTraslapes(horarioPropuesto, id);

        horarioExistente.actualizar(
                grupo,
                dia,
                request.horaInicio(),
                request.horaFin());

        horarioRepository.saveAndFlush(horarioExistente);

        return horarioMapper.entidadAResponse(horarioExistente);
    }

    @Override
    public void eliminar(Long id) {
        Horario horario = obtenerHorario(id);

        log.info("Eliminando horario con id: {}", id);

        horarioRepository.delete(horario);
        horarioRepository.flush();

        log.info("Horario con id {} eliminado", id);
    }

    private void validarSinTraslapes(Horario horario, Long idHorario) {
        Grupo grupo = horario.getGrupo();

        boolean traslapeEnGrupo =
                horarioRepository.existeTraslapeEnGrupo(
                        grupo.getId(),
                        horario.getDia(),
                        horario.getHoraInicio(),
                        horario.getHoraFin(),
                        idHorario);

        if (traslapeEnGrupo) {
            throw new ConflictoException(
                    "El grupo ya tiene un horario traslapado ese día");
        }

        boolean traslapeEnAula =
                horarioRepository.existeTraslapeEnAula(
                        grupo.getAula().getId(),
                        grupo.getPeriodo(),
                        grupo.getId(),
                        horario.getDia(),
                        horario.getHoraInicio(),
                        horario.getHoraFin(),
                        idHorario);

        if (traslapeEnAula) {
            throw new ConflictoException(
                    "El aula ya está ocupada por otro grupo en ese horario y periodo");
        }
    }

    private Horario obtenerHorario(Long id) {
        return ServiceUtils.obtenerEntidadOExcepcion(
                horarioRepository,
                id,
                Horario.class);
    }

    private Grupo obtenerGrupo(Long id) {
        return ServiceUtils.obtenerEntidadOExcepcion(
                grupoRepository,
                id,
                Grupo.class);
    }
}