package cl.levelup.levelupbackend.controller;

import cl.levelup.levelupbackend.dto.ResumenAdminResponse;
import cl.levelup.levelupbackend.service.ResumenAdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/resumen")
@Tag(name = "Resumen administrativo", description = "Contadores consultados directamente en PostgreSQL.")
@SecurityRequirement(name = "bearerAuth")
public class ResumenAdminController {

    private final ResumenAdminService resumenService;

    public ResumenAdminController(ResumenAdminService resumenService) {
        this.resumenService = resumenService;
    }

    @GetMapping
    @Operation(summary = "Consultar estadísticas", description = "Solo ADMINISTRADOR. Cuenta productos, usuarios y pedidos; " +
        "pedidosPendientes incluye solo PENDIENTE y productosStockBajo incluye stock menor o igual a 5.", responses = {
            @ApiResponse(responseCode = "200", description = "Contadores actuales"),
            @ApiResponse(responseCode = "401", description = "JWT ausente, inválido o vencido", content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
            @ApiResponse(responseCode = "403", description = "Se requiere ADMINISTRADOR", content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))})
    public ResumenAdminResponse consultar() {
        return resumenService.consultar();
    }
}
