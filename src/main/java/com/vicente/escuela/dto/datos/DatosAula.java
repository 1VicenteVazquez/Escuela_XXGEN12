package com.vicente.escuela.dto.datos;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Resumen de un aula")
public record DatosAula(

        @Schema(description = "Nombre del aula", example = "Aula 101")
        String nombre,

        @Schema(description = "Capacidad máxima de alumnos", example = "30")
        Integer capacidad
) {}
