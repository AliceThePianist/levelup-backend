package cl.levelup.levelupbackend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import cl.levelup.levelupbackend.util.ValidarRut;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;
import java.util.Locale;

public record RegistroRequest(
    @NotBlank(message = "Ingresa tu nombre.") @Size(min = 3, max = 50, message = "Ingresa un nombre de 3 a 50 caracteres.") String nombre,
    @NotBlank(message = "Ingresa tu apellido.") @Size(max = 100, message = "El apellido debe tener como máximo 100 caracteres.") String apellido,
    @NotBlank(message = "Ingresa tu RUT.") @Size(min = 7, max = 9, message = "El RUT debe tener de 7 a 9 caracteres, sin puntos ni guion.") String rut,
    @NotNull(message = "Ingresa tu fecha de nacimiento.") @Past(message = "Ingresa una fecha de nacimiento anterior a hoy.") LocalDate fechaNacimiento,
    @NotBlank(message = "Ingresa tu correo.") @Email(message = "Ingresa un correo electrónico válido.")
    @Size(max = 100, message = "El correo debe tener como máximo 100 caracteres.")
    @Pattern(regexp = "^[^\\s@]+@(duoc\\.cl|profesor\\.duoc\\.cl|gmail\\.com)$", message = "Usa un correo @duoc.cl, @profesor.duoc.cl o @gmail.com.") String correo,
    @Schema(format = "password", accessMode = Schema.AccessMode.WRITE_ONLY)
    @NotBlank(message = "Ingresa tu contraseña.") @Size(min = 6, max = 72, message = "La contraseña debe tener al menos 6 caracteres y como máximo 72 bytes.") String contrasena
) {
    public RegistroRequest {
        nombre = nombre == null ? null : nombre.trim();
        apellido = apellido == null ? null : apellido.trim();
        rut = ValidarRut.normalizar(rut);
        correo = correo == null ? null : correo.trim().toLowerCase(Locale.ROOT);
    }

    @Override
    public String toString() {
        return "RegistroRequest";
    }
}
