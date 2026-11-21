package cl.levelup.levelupbackend.controller;

import cl.levelup.levelupbackend.dto.PedidoRequest;
import cl.levelup.levelupbackend.dto.PedidoResponse;
import cl.levelup.levelupbackend.service.PedidoService;
import jakarta.validation.Valid;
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
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @PostMapping
    public ResponseEntity<PedidoResponse> crear(@Valid @RequestBody PedidoRequest solicitud, Principal principal) {
        var pedido = pedidoService.crear(principal.getName(), solicitud);
        return ResponseEntity.created(URI.create("/api/pedidos/" + pedido.id())).body(pedido);
    }

    @GetMapping("/mis-pedidos")
    public List<PedidoResponse> misPedidos(Principal principal) {
        return pedidoService.misPedidos(principal.getName());
    }

    @GetMapping("/{id}")
    public PedidoResponse consultar(@PathVariable Long id, Principal principal) {
        return pedidoService.consultar(id, principal.getName());
    }
}
