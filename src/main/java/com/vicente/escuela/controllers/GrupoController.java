package com.vicente.escuela.controllers;

import com.vicente.escuela.dto.grupos.GrupoRequest;
import com.vicente.escuela.dto.grupos.GrupoResponse;
import com.vicente.escuela.services.grupos.GrupoService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/grupos")
@Tag(name = "API Grupos", description = "Métodos para gestión de grupos")
public class GrupoController extends CrudController<GrupoRequest, GrupoResponse, GrupoService> {

    public GrupoController(GrupoService service) {
        super(service);
    }
}
