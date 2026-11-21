package cl.levelup.levelupbackend.dto;

import cl.levelup.levelupbackend.model.EstadoPedido;
import jakarta.validation.constraints.NotNull;

public record EstadoPedidoRequest(@NotNull EstadoPedido estado) {
}
