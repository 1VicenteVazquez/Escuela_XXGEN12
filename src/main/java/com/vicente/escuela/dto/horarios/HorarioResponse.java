package com.vicente.escuela.dto.horarios;

import com.vicente.escuela.dto.datos.DatosGrupo;
import io.swagger.v3.oas.annotations.media.Schema;



@Schema(description = "Horario de un grupo")
public record HorarioResponse(

        @Schema(description = "Identificador del horario", example = "1")
        Long id,

        @Schema(description = "Grupo al que pertenece",example =  "{\"curso\":\"Matemáticas I\",\"maestro\":\"Laura Martínez Martínez\",\"aula\":\"Aula 101\",\"periodo\":\"2025-01\"}")
        DatosGrupo grupo,

        @Schema(description = "Día y rango de horas", example = "Lunes 08:00 - 10:00")
        String horario
) {}
