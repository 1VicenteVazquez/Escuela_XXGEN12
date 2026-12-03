package com.vicente.escuela.controllers;

import com.vicente.escuela.dto.calificaciones.CalificacionRequest;
import com.vicente.escuela.dto.calificaciones.CalificacionResponse;
import com.vicente.escuela.services.calificaciones.CalificacionService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/calificaciones")
@Tag(name = "API Calificaciones", description = "Métodos para gestión de calificaciones")
public class CalificacionController extends CrudController<CalificacionRequest, CalificacionResponse, CalificacionService>{

    public CalificacionController(CalificacionService service) {
        super(service);
    }
}
