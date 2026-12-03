package com.vicente.escuela.mappers;

import com.vicente.escuela.dto.datos.DatosCurso;
import com.vicente.escuela.dto.datos.DatosMaestro;
import com.vicente.escuela.dto.maestros.MaestroRequest;
import com.vicente.escuela.dto.maestros.MaestroResponse;
import com.vicente.escuela.entities.Grupo;
import com.vicente.escuela.entities.Maestro;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;


@Component
@RequiredArgsConstructor
public class MaestroMapper implements CommonMapper<MaestroRequest, MaestroResponse, Maestro> {

    private final CursoMapper cursoMapper;

    @Override
    public Maestro requestAEntidad(MaestroRequest request) {
        return request == null
                ? null
                :Maestro.crear(
                request.nombre(),
                request.apellidoPaterno(),
                request.apellidoMaterno(),
                request.email(),
                request.telefono());
    }

    @Override
    public MaestroResponse entidadAResponse(Maestro entidad) {

        return entidad == null
                ? null
                : new MaestroResponse(
                entidad.getId(),
                entidad.obtenerNombreCompleto(),
                entidad.getEmail(),
                entidad.getTelefono(),
                entidadADatosCurso(entidad));
    }

    public List<DatosCurso> entidadADatosCurso(Maestro entidad) {
        return entidad == null
                ? List.of()
                : entidad.getGrupos().stream()
                .map(Grupo::getCurso)
                .map(cursoMapper::entidadADatosCurso)
                .toList();
    }

    public DatosMaestro entidadADatosMaestro(Maestro maestro) {
        return maestro == null
                ? null
                : new DatosMaestro(
                maestro.obtenerNombreCompleto(),
                maestro.getEmail(),
                maestro.getTelefono());
    }

//    public DatosMaestro entidadADatosMaestro(Maestro maestro) {
//        return maestro == null
//                ? null
//                : new DatosMaestro(
//                maestro.obtenerNombreCompleto(),
//                maestro.getEmail(),
//                telefonoComoTexto(maestro));
//    }
//
//    private String telefonoComoTexto(Maestro maestro) {
//        return maestro.getTelefono();
//    }
}

