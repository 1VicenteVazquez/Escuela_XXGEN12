package com.vicente.escuela.controllers;

import com.vicente.escuela.dto.cursos.CursoRequest;
import com.vicente.escuela.dto.cursos.CursoResponse;
import com.vicente.escuela.services.cursos.CursoService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cursos")
@Tag(name = "API Curso", description = "Métodos para gestión de curso")
public class CursoController  extends CrudController<CursoRequest, CursoResponse, CursoService>{
    public CursoController(CursoService service) {
        super(service);
    }
}
