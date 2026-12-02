package com.vicente.escuela.services.aulas;


import com.vicente.escuela.dto.aulas.AulaRequest;
import com.vicente.escuela.dto.aulas.AulaResponse;

import com.vicente.escuela.entities.Aula;

import com.vicente.escuela.mappers.AulaMapper;
import com.vicente.escuela.repositories.AulaRepository;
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
public class AulaServiceImpl implements AulaService{

    private final AulaMapper aulaMapper;
    private final AulaRepository aulaRepository;

    @Override
    @Transactional(readOnly = true)
    public List<AulaResponse> listar() {
        return aulaRepository.findAll().stream()
                .map(aulaMapper::entidadAResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AulaResponse obtenerPorId(Long id) {

        log.info("Obteniendo Aula con id: {}", id);
        Aula aula = obtenerAula(id);
        return aulaMapper.entidadAResponse(aula);
    }

    @Override
    public AulaResponse registrar(AulaRequest request) {

        log.info("Registrando Aulas");
//        validarDatosUnicos(request);

        Aula aula = aulaMapper.requestAEntidad(request);
        aulaRepository.saveAndFlush(aula);

        log.info("Nueva Aula  {} registrado", aula);

        return aulaMapper.entidadAResponse(aula);

    }

    @Override
    public AulaResponse actualizar(AulaRequest request, Long id) {
        Aula aula = obtenerAula(id);

        log.info("Actualizando Aula con id: {}", id);

        // Se pasa el 'id' para ignorar al mismo maestro en la validación
//        validarDatosUnicos(request, id);

        aula.actualizar(
                request.nombre(),
                request.capacidad()
        );

        aulaRepository.saveAndFlush(aula);

        return aulaMapper.entidadAResponse(aula);
    }



    @Override
    public void eliminar(Long id) {
        Aula aula = obtenerAula(id);

        log.info("Eliminando aula con el id: {}", id);

        aulaRepository.delete(aula);
        aulaRepository.flush();

        log.info("Maestro {} eliminado", aula);

    }

//--------generic metod
    private Aula obtenerAula(Long id) {
        return ServiceUtils.obtenerEntidadOExcepcion(
                aulaRepository, id, Aula.class
        );
    }

//    private void validarDatosUnicos(AlumnoRequest request) {
//        log.info("Validando un email unico....");
//
//        if (aulaRepository.existsByEmailIgnoreCase(request.email().trim())) {
//            throw new ConflictoException("Ya existe un maestro registrado con ese email: " + request.email());
//        }
//
//        log.info("Validando un telefono unico....");
//
//        if (aulaRepository.existsByTelefono(request.telefono().trim())) {
//            throw new ConflictoException("Ya existe un maestro registrado con ese telefono: " + request.telefono());
//        }
//    }


}
