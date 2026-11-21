package cl.levelup.levelupbackend.controller;

import cl.levelup.levelupbackend.dto.ResumenAdminResponse;
import cl.levelup.levelupbackend.service.ResumenAdminService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/resumen")
public class ResumenAdminController {

    private final ResumenAdminService resumenService;

    public ResumenAdminController(ResumenAdminService resumenService) {
        this.resumenService = resumenService;
    }

    @GetMapping
    public ResumenAdminResponse consultar() {
        return resumenService.consultar();
    }
}
