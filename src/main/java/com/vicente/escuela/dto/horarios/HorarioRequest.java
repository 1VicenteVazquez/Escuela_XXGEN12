package com.vicente.escuela.dto.horarios;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

@Schema(description = "Datos para registrar o actualizar un horario")
public record HorarioRequest(

        @Schema(description = "ID del grupo", example = "1")
        @NotNull(message = "El ID del grupo es requerido")
        @Positive(message = "El ID del grupo debe ser positivo")
        Long idGrupo,

        @Schema(description = "Día de la semana", example = "Lunes")
        @NotBlank(message = "El día es requerido")
        String dia,

        @Schema(description = "Hora de inicio (HH:mm)", example = "08:00")
        @NotBlank(message = "La hora de inicio es requerida")
        @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$",
                message = "La hora de inicio debe tener el formato HH:mm")
        String horaInicio,

        @Schema(description = "Hora de fin (HH:mm), posterior a la de inicio", example = "10:00")
        @NotBlank(message = "La hora de fin es requerida")
        @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$",
                message = "La hora de fin debe tener el formato HH:mm")
        String horaFin
) {}
