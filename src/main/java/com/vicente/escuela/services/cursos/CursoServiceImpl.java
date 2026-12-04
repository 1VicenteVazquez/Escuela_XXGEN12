package com.vicente.escuela.services.cursos;

import com.vicente.escuela.dto.cursos.CursoRequest;
import com.vicente.escuela.dto.cursos.CursoResponse;
import com.vicente.escuela.entities.Curso;
import com.vicente.escuela.exceptions.ConflictoException;
import com.vicente.escuela.exceptions.EntidadRelacionadaException;
import com.vicente.escuela.mappers.CursoMapper;
import com.vicente.escuela.repositories.CursoRepository;
import com.vicente.escuela.repositories.GrupoRepository;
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
public class CursoServiceImpl implements CursoService {

    private final CursoMapper cursoMapper;
    private final CursoRepository cursoRepository;
    private final GrupoRepository grupoRepository;

    @Override
    @Transactional(readOnly = true)
    public List<CursoResponse> listar() {
        return cursoRepository.findAll().stream()
                .map(cursoMapper::entidadAResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CursoResponse obtenerPorId(Long id) {

        log.info("Obteniendo Aula con id: {}", id);
        Curso curso = obtenerCurso(id);
        return cursoMapper.entidadAResponse(curso);
    }



    @Override
    public CursoResponse registrar(CursoRequest request) {
        log.info("Registrando Aulas");
        validarDatosUnicos(request.nombre(), null);

        Curso curso = cursoMapper.requestAEntidad(request);
        cursoRepository.saveAndFlush(curso);

        log.info("Nueva Aula  {} registrado", curso);

        return cursoMapper.entidadAResponse(curso);
    }

    @Override
    public CursoResponse actualizar(CursoRequest request, Long id) {
        Curso  curso= obtenerCurso(id);

        log.info("Actualizando Curso con id: {}", id);

        // Se pasa el 'id' para ignorar al mismo maestro en la validación
        validarDatosUnicos(request.nombre(), id);

        curso.actualizar(
                request.nombre(),
                request.descripcion(),
                request.creditos()
        );

        cursoRepository.saveAndFlush(curso);

        return cursoMapper.entidadAResponse(curso);
    }

    @Override
    public void eliminar(Long id) {
        Curso curso = obtenerCurso(id);

        log.info("Eliminando curso con el id: {}", id);

        if (grupoRepository.existsByCurso_Id(id)) {
            throw new EntidadRelacionadaException("No se puede eliminar el curso porque tiene grupos asignados");
        }

        cursoRepository.delete(curso);
        cursoRepository.flush();

        log.info("Curso {} eliminado", curso);

    }

    private Curso obtenerCurso(Long id) {
        return ServiceUtils.obtenerEntidadOExcepcion(
                cursoRepository, id, Curso.class
        );
    }

    private void validarDatosUnicos(String nombre, Long id) {
        String nombreNormalizado = nombre.trim();
        boolean duplicado = id == null
                ? cursoRepository.existsByNombreIgnoreCase(nombreNormalizado)
                : cursoRepository.existsByNombreIgnoreCaseAndIdNot(nombreNormalizado, id);
        if (duplicado) {
            throw new ConflictoException("Ya existe un curso con ese nombre");
        }
    }
}
