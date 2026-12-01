package com.vicente.escuela.dto.inscripciones;


import com.vicente.escuela.dto.datos.DatosAlumno;
import com.vicente.escuela.dto.datos.DatosGrupo;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Inscripción de un alumno a un grupo")
public record InscripcionResponse(

        @Schema(description = "Identificador de la inscripción", example = "1")
        Long id,

        @Schema(description = "Alumno inscrito")
        DatosAlumno alumno,

        @Schema(description = "Grupo de la inscripción")
        DatosGrupo grupo,

        @Schema(description = "Calificación; null si aún no existe", example = "8.5")
        BigDecimal calificacion,

        @Schema(description = "Fecha de inscripción (dd/MM/yyyy)", example = "11/02/2026")
        String fechaInscripcion
) {}
