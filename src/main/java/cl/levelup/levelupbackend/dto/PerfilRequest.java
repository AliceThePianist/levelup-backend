package cl.levelup.levelupbackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PerfilRequest(
    @NotBlank(message = "Ingresa tu nombre.") @Size(min = 3, max = 50, message = "Ingresa un nombre de 3 a 50 caracteres.") String nombre,
    @NotBlank(message = "Ingresa tu apellido.") @Size(max = 100, message = "El apellido debe tener como máximo 100 caracteres.") String apellido
) {
    public PerfilRequest {
        nombre = nombre == null ? null : nombre.trim();
        apellido = apellido == null ? null : apellido.trim();
    }
}
