package cl.levelup.levelupbackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PerfilRequest(
    @NotBlank @Size(min = 3, max = 100) String nombre,
    @NotBlank @Size(max = 100) String apellido
) {
    public PerfilRequest {
        nombre = nombre == null ? null : nombre.trim();
        apellido = apellido == null ? null : apellido.trim();
    }
}
