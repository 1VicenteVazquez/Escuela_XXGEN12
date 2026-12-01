package com.vicente.escuela.dto.calificaciones;

import com.vicente.escuela.dto.datos.DatosInscripcion;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Calificación de una inscripción")
public record CalificacionResponse(

        @Schema(description = "Identificador de la calificación", example = "2")
        Long id,

        @Schema(description = "Inscripción calificada")
        DatosInscripcion inscripcion,

        @Schema(description = "Calificación", example = "9")
        BigDecimal calificacion,

        @Schema(description = "Fecha de registro (dd/MM/yyyy)", example = "11/02/2026")
        String fechaRegistro
) {}