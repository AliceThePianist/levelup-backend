package cl.levelup.levelupbackend.controller;

import cl.levelup.levelupbackend.dto.EstadoPedidoRequest;
import cl.levelup.levelupbackend.dto.PedidoResponse;
import cl.levelup.levelupbackend.service.PedidoService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/pedidos")
@Tag(name = "Administración de pedidos", description = "Consulta para ADMINISTRADOR y VENDEDOR; cambios solo para ADMINISTRADOR.")
@SecurityRequirement(name = "bearerAuth")
@ApiResponses({@ApiResponse(responseCode = "401", description = "JWT ausente, inválido o vencido", content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
    @ApiResponse(responseCode = "403", description = "Se requiere ADMINISTRADOR", content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))})
public class AdminPedidoController {

    private final PedidoService pedidoService;

    public AdminPedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @GetMapping
    @Operation(summary = "Listar todos los pedidos", responses = @ApiResponse(responseCode = "200", description = "Historial general"))
    public List<PedidoResponse> listar() {
        return pedidoService.listar();
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Cambiar estado de pedido", description = "PENDIENTE permite EN_PREPARACION o CANCELADO; " +
        "EN_PREPARACION permite FINALIZADO o CANCELADO. Cancelar repone stock una sola vez. " +
        "FINALIZADO y CANCELADO no se reabren. Repetir el mismo estado no duplica operaciones.", responses = {
            @ApiResponse(responseCode = "200", description = "Pedido con su estado actual"),
            @ApiResponse(responseCode = "400", description = "Estado inválido", content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
            @ApiResponse(responseCode = "404", description = "Pedido inexistente", content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
            @ApiResponse(responseCode = "409", description = "Transición no permitida o inventario ocupado", content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))})
    public PedidoResponse cambiarEstado(@PathVariable Long id, @Valid @RequestBody EstadoPedidoRequest solicitud) {
        return pedidoService.cambiarEstado(id, solicitud.estado());
    }
}
