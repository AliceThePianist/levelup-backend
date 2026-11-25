package cl.levelup.levelupbackend.controller;

import cl.levelup.levelupbackend.dto.PedidoRequest;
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
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
@Tag(name = "Pedidos", description = "Pedidos del cliente autenticado. No se realizan pagos.")
@SecurityRequirement(name = "bearerAuth")
@ApiResponses({@ApiResponse(responseCode = "401", description = "JWT ausente, inválido o vencido", content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
    @ApiResponse(responseCode = "403", description = "El rol no permite esta operación", content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))})
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @PostMapping
    @Operation(summary = "Registrar pedido", description = "Solo CLIENTE. Envía ID y cantidad de cada producto. " +
        "El servidor calcula precios, descuento Duoc y total, y descuenta stock en una transacción. " +
        "Estado inicial PENDIENTE y pagado=false.", responses = {
            @ApiResponse(responseCode = "201", description = "Pedido registrado e inventario actualizado"),
            @ApiResponse(responseCode = "400", description = "Productos o cantidades inválidos", content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
            @ApiResponse(responseCode = "409", description = "Stock insuficiente o producto no disponible", content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))})
    public ResponseEntity<PedidoResponse> crear(@Valid @RequestBody PedidoRequest solicitud, Principal principal) {
        var pedido = pedidoService.crear(principal.getName(), solicitud);
        return ResponseEntity.created(URI.create("/api/pedidos/" + pedido.id())).body(pedido);
    }

    @GetMapping("/mis-pedidos")
    @Operation(summary = "Consultar mi historial", description = "Solo CLIENTE. Orden descendente por fecha.",
        responses = @ApiResponse(responseCode = "200", description = "Pedidos del cliente, o arreglo vacío"))
    public List<PedidoResponse> misPedidos(Principal principal) {
        return pedidoService.misPedidos(principal.getName());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar un pedido", description = "Accesible al cliente propietario y a ADMINISTRADOR. " +
        "Consultar el pedido de otro cliente devuelve 404.", responses = {
            @ApiResponse(responseCode = "200", description = "Pedido con detalles e importes registrados"),
            @ApiResponse(responseCode = "404", description = "Pedido inexistente o ajeno al cliente", content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))})
    public PedidoResponse consultar(@PathVariable Long id, Principal principal) {
        return pedidoService.consultar(id, principal.getName());
    }
}
