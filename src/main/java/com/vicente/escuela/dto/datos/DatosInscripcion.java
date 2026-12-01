package com.vicente.escuela.dto.datos;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Resumen de una inscripción")
public record DatosInscripcion(

        @Schema(description = "Alumno inscrito")
        DatosAlumno alumno,

        @Schema(description = "Grupo de la inscripción")
        DatosGrupo grupo,

        @Schema(description = "Fecha de inscripción (dd/MM/yyyy)", example = "11/02/2026")
        String fechaInscripcion
) {}
