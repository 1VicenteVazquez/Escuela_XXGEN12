package com.vicente.escuela.dto.datos;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Resumen de un alumno")
public record DatosAlumno(

        @Schema(description = "Nombre completo", example = "Juan Pérez López")
        String nombre,

        @Schema(description = "Matrícula de 10 caracteres", example = "A202500001")
        String matricula,

        @Schema(description = "Correo institucional", example = "juan.perez@alumnos.com")
        String email,

        @Schema(description = "Fecha de ingreso (dd/MM/yyyy)", example = "10/01/2025")
        String fechaIngreso
) {}
