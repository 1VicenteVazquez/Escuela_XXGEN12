package com.vicente.escuela.dto.cursos;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Datos para registrar o actualizar un curso")
public record CursoRequest(

        @Schema(description = "Nombre único del curso", example = "Matemáticas I")
        @NotBlank(message = "El nombre es requerido")
        @Size(max = 100, message = "El nombre no puede exceder 100 caracteres")
        String nombre,

        @Schema(description = "Descripción opcional del curso",
                example = "Fundamentos matemáticos para nivel básico")
        @Size(max = 200, message = "La descripción no puede exceder 200 caracteres")
        String descripcion,

        @Schema(description = "Créditos del curso", example = "6")
        @NotNull(message = "Los créditos son requeridos")
        @Positive(message = "Los créditos deben ser positivos")
        @Max(value = 99, message = "Los créditos no pueden ser mayores a 99")
        Integer creditos
) {}
