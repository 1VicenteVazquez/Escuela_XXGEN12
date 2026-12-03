package com.vicente.escuela.mappers;

import com.vicente.escuela.dto.aulas.AulaRequest;
import com.vicente.escuela.dto.aulas.AulaResponse;
import com.vicente.escuela.dto.datos.DatosAula;
import com.vicente.escuela.entities.Aula;
import org.springframework.stereotype.Component;

@Component
public class AulaMapper implements CommonMapper<AulaRequest, AulaResponse, Aula> {

    @Override
    public Aula requestAEntidad(AulaRequest request) {
        return request == null
                ? null
                : Aula.crear(request.nombre(), request.capacidad());
    }

    @Override
    public AulaResponse entidadAResponse(Aula aula) {
        return aula == null
                ? null
                : new AulaResponse(
                    aula.getId(),
                    aula.getNombre(),
                    aula.getCapacidad());
    }

    public DatosAula entidadADatosAula(Aula aula) {
        return aula == null
                ? null
                : new DatosAula(aula.getNombre(), aula.getCapacidad());
    }

//    // Resumen sin id, para anidar en GrupoResponse
//    public DatosAula entidadADatosAula(Aula aula) {
//        return aula == null
//                ? null
//                : new DatosAula(aula.getNombre(), aula.getCapacidad());
//    }
}
