package com.vicente.escuela.dto.alumnos;

import com.vicente.escuela.dto.datos.DatosCalificacion;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "Alumno con sus calificaciones y promedio")
public record AlumnoResponse(

        @Schema(description = "Identificador del alumno", example = "1")
        Long id,

        @Schema(description = "Nombre completo", example = "Juan Pérez López")
        String nombre,

        @Schema(description = "Correo institucional generado", example = "juan.perez@alumnos.com")
        String email,

        @Schema(description = "Matrícula generada", example = "A202500001")
        String matricula,

        @Schema(description = "Fecha de ingreso (dd/MM/yyyy)", example = "10/01/2025")
        String fechaIngreso,

        @Schema(description = "Materias inscritas con su calificación (null si no existe)")
        List<DatosCalificacion> calificaciones,

        @Schema(description = "Promedio del alumno", example = "8.00")
        BigDecimal promedio
) {}