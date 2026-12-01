package com.vicente.escuela.services.maestros;

import com.vicente.escuela.dto.maestros.MaestroRequest;
import com.vicente.escuela.dto.maestros.MaestroResponse;
import com.vicente.escuela.entities.Maestro;
import com.vicente.escuela.exceptions.ConflictoException;
import com.vicente.escuela.exceptions.EntidadRelacionadaException;
import com.vicente.escuela.mappers.MaestroMapper;
import com.vicente.escuela.repositories.GrupoRepository;
import com.vicente.escuela.repositories.MaestroRepository;
// import com.vicente.escuela.utils.ServiceUtils; // <-- Descomenta y ajusta si está en otro paquete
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
public class MaestroServiceImpl implements MaestroService {

    private final MaestroRepository maestroRepository;
    private final GrupoRepository grupoRepository;
    private final MaestroMapper maestroMapper;

    @Override
    @Transactional(readOnly = true)
    public List<MaestroResponse> listar() {
        log.info("Listando todos los Maestros");

        return maestroRepository.findAll().stream()
                .map(maestroMapper::entidadAResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MaestroResponse obtenerPorId(Long id) {
        log.info("Obteniendo Maestro con id: {}", id);
        Maestro maestro = obtenerMaestro(id);
        return maestroMapper.entidadAResponse(maestro);
    }

    @Override
    public MaestroResponse registrar(MaestroRequest request) {
        log.info("Registrando Maestro");

        validarDatosUnicos(request);

        Maestro maestro = maestroMapper.requestAEntidad(request, generarEmail(request), generarMatricula(request));
        maestroRepository.saveAndFlush(maestro);

        log.info("Nuevo Maestro {} registrado", maestro.obtenerNombreCompleto());

        return maestroMapper.entidadAResponse(maestro);
    }

    @Override
    public MaestroResponse actualizar(MaestroRequest request, Long id) {
        Maestro maestro = obtenerMaestro(id);

        log.info("Actualizando Maestro con id: {}", id);

        // Se pasa el 'id' para ignorar al mismo maestro en la validación
        validarDatosUnicos(request, id);

        maestro.actualizar(
                request.nombre(),
                request.apellidoPaterno(),
                request.apellidoMaterno(),
                request.email(),
                request.telefono()
        );

        maestroRepository.saveAndFlush(maestro);

        return maestroMapper.entidadAResponse(maestro);
    }

    @Override
    public void eliminar(Long id) {
        Maestro maestro = obtenerMaestro(id);

        log.info("Eliminando maestro con el id: {}", id);
        if (grupoRepository.existsByMaestroId(id)) {
            throw new EntidadRelacionadaException(
                    "No se puede eliminar el maestro ya que tiene grupos asignados"
            );
        }

        maestroRepository.delete(maestro);
        maestroRepository.flush();

        log.info("Maestro {} eliminado", maestro.obtenerNombreCompleto());
    }

    private Maestro obtenerMaestro(Long id) {
        return ServiceUtils.obtenerEntidadOExcepcion(
                maestroRepository, id, Maestro.class
        );
    }

    private void validarDatosUnicos(MaestroRequest request) {
        log.info("Validando un email unico....");

        if (maestroRepository.existsByEmailIgnoreCase(request.email().trim())) {
            throw new ConflictoException("Ya existe un maestro registrado con ese email: " + request.email());
        }

        log.info("Validando un telefono unico....");

        if (maestroRepository.existsByTelefono(request.telefono().trim())) {
            throw new ConflictoException("Ya existe un maestro registrado con ese telefono: " + request.telefono());
        }
    }

    private void validarDatosUnicos(MaestroRequest request, Long id) {
        log.info("Validando cambio de un email unico....");

        if (maestroRepository.existsByEmailIgnoreCaseAndIdNot(request.email().trim(), id)) {
            throw new ConflictoException("Ya existe un maestro registrado con ese email: " + request.email());
        }

        log.info("Validando cambio de un telefono unico....");

        if (maestroRepository.existsByTelefonoAndIdNot(request.telefono().trim(), id)) {
            throw new ConflictoException("Ya existe un maestro registrado con ese telefono: " + request.telefono());
        }
    }
}
