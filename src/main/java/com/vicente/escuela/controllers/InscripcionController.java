package com.vicente.escuela.controllers;


import com.vicente.escuela.dto.inscripciones.InscripcionRequest;
import com.vicente.escuela.dto.inscripciones.InscripcionResponse;
import com.vicente.escuela.services.inscripciones.InscripcionService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inscripciones")
@Tag(name = "API Inscripcciones", description = "Métodos para gestión de Inscripcciones")
public class InscripcionController extends  CrudController<InscripcionRequest, InscripcionResponse, InscripcionService>{
    public InscripcionController(InscripcionService service) {
        super(service);
    }
}
