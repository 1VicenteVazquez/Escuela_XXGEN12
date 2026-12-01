package com.vicente.escuela.dto.datos;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Datos de una Calificacion")
public record DatosCalificacion(

        @Schema(description = "Nombre del curso", example = "Bases de Datos")
        String curso,

        @Schema(description = "Periodo (yyyy-MM)", example = "2025-01")
        String periodo,

        @Schema(description = "Calificación; null si aún no existe", example = "8")
        BigDecimal calificacion

) {}
