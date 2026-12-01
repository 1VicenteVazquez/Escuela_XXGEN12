package com.vicente.escuela.dto.datos;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Resumen de un maestro")
public record DatosMaestro(

        @Schema(description = "Nombre completo", example = "Laura Martínez Martínez")
        String nombre,

        @Schema(description = "Correo electrónico", example = "laura.martinez@escuela.com")
        String email,

        @Schema(description = "Teléfono", example = "5551010789")
        String telefono
) {}
