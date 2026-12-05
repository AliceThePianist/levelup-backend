package cl.levelup.levelupbackend.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Locale;

public record LoginRequest(
    @NotBlank(message = "Ingresa tu correo.") @Email(message = "Ingresa un correo electrónico válido.") String correo,
    @Schema(format = "password", accessMode = Schema.AccessMode.WRITE_ONLY)
    @NotBlank(message = "Ingresa tu contraseña.") @Size(min = 6, max = 72, message = "La contraseña debe tener al menos 6 caracteres y como máximo 72 bytes.") String contrasena
) {
    public LoginRequest {
        correo = correo == null ? null : correo.trim().toLowerCase(Locale.ROOT);
    }

    @Override
    public String toString() {
        return "LoginRequest";
    }
}
