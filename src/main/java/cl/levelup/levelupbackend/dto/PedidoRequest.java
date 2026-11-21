package cl.levelup.levelupbackend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public record PedidoRequest(
    @NotEmpty @Size(max = 100) List<@NotNull @Valid Item> productos
) {
    public record Item(@NotNull @Positive Long id, @NotNull @Positive Long cantidad) {
    }
}
