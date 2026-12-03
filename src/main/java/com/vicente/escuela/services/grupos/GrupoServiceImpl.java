package com.vicente.escuela.services.grupos;

import com.vicente.escuela.dto.grupos.GrupoRequest;
import com.vicente.escuela.dto.grupos.GrupoResponse;
import com.vicente.escuela.entities.Aula;
import com.vicente.escuela.entities.Curso;
import com.vicente.escuela.entities.Grupo;
import com.vicente.escuela.entities.Maestro;
import com.vicente.escuela.exceptions.ConflictoException;
import com.vicente.escuela.exceptions.EntidadRelacionadaException;
import com.vicente.escuela.mappers.GrupoMapper;
import com.vicente.escuela.repositories.AulaRepository;
import com.vicente.escuela.repositories.CursoRepository;
import com.vicente.escuela.repositories.GrupoRepository;
import com.vicente.escuela.repositories.HorarioRepository;
import com.vicente.escuela.repositories.InscripcionRepository;
import com.vicente.escuela.repositories.MaestroRepository;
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
public class GrupoServiceImpl implements GrupoService {

    private final GrupoRepository grupoRepository;
    private final CursoRepository cursoRepository;
    private final MaestroRepository maestroRepository;
    private final AulaRepository aulaRepository;
    private final InscripcionRepository inscripcionRepository;
    private final HorarioRepository horarioRepository;
    private final GrupoMapper grupoMapper;

    @Override
    @Transactional(readOnly = true)
    public List<GrupoResponse> listar() {
        log.info("Listando todos los grupos");

        return grupoRepository.findAll().stream()
                .map(grupoMapper::entidadAResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public GrupoResponse obtenerPorId(Long id) {
        log.info("Obteniendo grupo con id: {}", id);

        Grupo grupo = obtenerGrupo(id);
        return grupoMapper.entidadAResponse(grupo);
    }

    @Override
    public GrupoResponse registrar(GrupoRequest request) {
        log.info("Registrando grupo para curso {}, maestro {}, aula {} y periodo {}",
                request.idCurso(), request.idMaestro(), request.idAula(), request.periodo());

        Curso curso = obtenerCurso(request.idCurso());
        Maestro maestro = obtenerMaestro(request.idMaestro());
        Aula aula = obtenerAula(request.idAula());

        validarCombinacionUnica(request, null);

        Grupo grupo = grupoMapper.requestAEntidad(request, curso, maestro, aula);
        grupoRepository.saveAndFlush(grupo);

        log.info("Grupo registrado con id: {}", grupo.getId());
        return grupoMapper.entidadAResponse(grupo);
    }

    @Override
    public GrupoResponse actualizar(GrupoRequest request, Long id) {
        log.info("Actualizando grupo con id: {}", id);

        Grupo grupo = obtenerGrupo(id);
        Curso curso = obtenerCurso(request.idCurso());
        Maestro maestro = obtenerMaestro(request.idMaestro());
        Aula aula = obtenerAula(request.idAula());

        validarCombinacionUnica(request, id);

        grupo.actualizar(request.periodo(), curso, maestro, aula);
        grupoRepository.saveAndFlush(grupo);

        return grupoMapper.entidadAResponse(grupo);
    }

    @Override
    public void eliminar(Long id) {
        Grupo grupo = obtenerGrupo(id);

        log.info("Eliminando grupo con id: {}", id);

        if (inscripcionRepository.existsByGrupo_Id(id)) {
            throw new EntidadRelacionadaException(
                    "No se puede eliminar el grupo porque tiene inscripciones asociadas");
        }

        if (horarioRepository.existsByGrupo_Id(id)) {
            throw new EntidadRelacionadaException(
                    "No se puede eliminar el grupo porque tiene horarios asociados");
        }

        grupoRepository.delete(grupo);
        grupoRepository.flush();

        log.info("Grupo con id {} eliminado", id);
    }

    private void validarCombinacionUnica(GrupoRequest request, Long idGrupo) {
        boolean existeCombinacion = idGrupo == null
                ? grupoRepository.existsByCurso_IdAndMaestro_IdAndAula_IdAndPeriodo(
                        request.idCurso(), request.idMaestro(), request.idAula(), request.periodo())
                : grupoRepository.existsByCurso_IdAndMaestro_IdAndAula_IdAndPeriodoAndIdNot(
                        request.idCurso(), request.idMaestro(), request.idAula(), request.periodo(), idGrupo);

        if (existeCombinacion) {
            throw new ConflictoException(
                    "Ya existe un grupo con el mismo curso, maestro, aula y periodo");
        }
    }

    private Grupo obtenerGrupo(Long id) {
        return ServiceUtils.obtenerEntidadOExcepcion(
                grupoRepository, id, Grupo.class);
    }

    private Curso obtenerCurso(Long id) {
        return ServiceUtils.obtenerEntidadOExcepcion(
                cursoRepository, id, Curso.class);
    }

    private Maestro obtenerMaestro(Long id) {
        return ServiceUtils.obtenerEntidadOExcepcion(
                maestroRepository, id, Maestro.class);
    }

    private Aula obtenerAula(Long id) {
        return ServiceUtils.obtenerEntidadOExcepcion(
                aulaRepository, id, Aula.class);
    }
}
