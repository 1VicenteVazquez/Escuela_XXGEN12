package com.vicente.escuela.dto.calificaciones;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

@Schema(description = "Datos para registrar o actualizar una calificación")
public record CalificacionRequest(

        @Schema(description = "ID de la inscripción", example = "15")
        @NotNull(message = "El ID de la inscripción es requerido")
        @Positive(message = "El ID de la inscripción debe ser positivo")
        Long idInscripcion,

        @Schema(description = "Calificación de 0 a 10", example = "8.5")
        @NotNull(message = "La calificación es requerida")
        @DecimalMin(value = "0.0", message = "La calificación no puede ser menor a 0")
        @DecimalMax(value = "10.0", message = "La calificación no puede ser mayor a 10")
        @Digits(integer = 2, fraction = 1, message = "La calificación admite máximo 1 decimal")
        BigDecimal calificacion
) {}
