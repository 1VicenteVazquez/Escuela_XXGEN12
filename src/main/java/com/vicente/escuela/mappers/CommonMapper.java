package com.vicente.escuela.mappers;

import com.vicente.escuela.dto.alumnos.AlumnoRequest;

public interface CommonMapper<RQ, RS, E> {

    E requestAEntidad(AlumnoRequest request, String s, String string);

    RS entidadAResponse(E entidad);
}

