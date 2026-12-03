package com.vicente.escuela.services.aulas;


import com.vicente.escuela.dto.aulas.AulaRequest;
import com.vicente.escuela.dto.aulas.AulaResponse;

import com.vicente.escuela.entities.Aula;
import com.vicente.escuela.exceptions.ConflictoException;
import com.vicente.escuela.exceptions.EntidadRelacionadaException;
import com.vicente.escuela.mappers.AulaMapper;
import com.vicente.escuela.repositories.AulaRepository;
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
public class AulaServiceImpl implements AulaService{

    private final AulaMapper aulaMapper;
    private final AulaRepository aulaRepository;
    private final GrupoRepository grupoRepository;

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

        if (aulaRepository.existsByNombreIgnoreCase(request.nombre().trim())) {
            throw new ConflictoException(
                    "Ya existe un Aula registrada con ese nombre: " + request.nombre());
        }

        Aula aula = aulaMapper.requestAEntidad(request);
        aulaRepository.saveAndFlush(aula);

        log.info("Nueva Aula  {} registrado", aula);

        return aulaMapper.entidadAResponse(aula);

    }

    @Override
    public AulaResponse actualizar(AulaRequest request, Long id) {
        log.info("Obteniedno Aula con id: {}", id);
        Aula aula = obtenerAula(id);

        validarNombreUnico(request.nombre(), id);

        log.info("Actualizando Aula con id: {}", id);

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

        if(grupoRepository.existsByAulaId(id)){
            throw new EntidadRelacionadaException(
                    "No se puede eliminar el aula por que tiene grupos relacionados ");
        }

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

    private void validarNombreUnico(String nombre, Long id){
        log.info("Validando que el nombre del Aula sea unico");

        if (aulaRepository.existsByNombreIgnoreCaseAndIdNot(nombre.trim(), id)){
            throw new ConflictoException("" +
                    "Ya existe un Aula registrada con ese nombre: " + nombre);
        }
    }


}
