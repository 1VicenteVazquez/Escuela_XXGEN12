package com.vicente.escuela.dto.aulas;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Datos para registrar o actualizar un aula")
public record AulaRequest(

        @Schema(description = "Nombre único del aula", example = "Aula 101")
        @NotBlank(message = "El nombre es requerido")
        @Size(max = 30, message = "El nombre no puede exceder 30 caracteres")
        String nombre,

        @Schema(description = "Capacidad máxima de alumnos", example = "30")
        @NotNull(message = "La capacidad es requerida")
        @Positive(message = "La capacidad debe ser positiva")
        @Max(value = 9999, message = "La capacidad no puede ser mayor a 9999")
        Integer capacidad
) {}
