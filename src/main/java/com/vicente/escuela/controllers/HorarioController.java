package com.vicente.escuela.controllers;

import com.vicente.escuela.dto.horarios.HorarioRequest;
import com.vicente.escuela.dto.horarios.HorarioResponse;
import com.vicente.escuela.services.horarios.HorarioService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/horarios")
@Tag(name = "API Horarios", description = "Métodos para gestión de horarios")
public class HorarioController extends CrudController<HorarioRequest, HorarioResponse, HorarioService>{

    public HorarioController(HorarioService service) {
        super(service);
    }
}

