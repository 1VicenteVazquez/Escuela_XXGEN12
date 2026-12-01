package com.vicente.escuela.dto.grupos;

import com.vicente.escuela.dto.datos.DatosAula;
import com.vicente.escuela.dto.datos.DatosCurso;
import com.vicente.escuela.dto.datos.DatosMaestro;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Grupo con su curso, maestro, aula y horarios")
public record GrupoResponse(

        @Schema(description = "Identificador del grupo", example = "1")
        Long id,

        @Schema(description = "Curso que se imparte")
        DatosCurso curso,

        @Schema(description = "Maestro que lo imparte")
        DatosMaestro maestro,

        @Schema(description = "Aula asignada")
        DatosAula aula,

        @Schema(description = "Horarios del grupo",
                example = "[\"Lunes 08:00 - 10:00\", \"Miércoles 08:00 - 10:00\"]")
        List<String> horarios,

        @Schema(description = "Periodo académico (yyyy-MM)", example = "2026-01")
        String periodo
) {}
