package cl.levelup.levelupbackend.dto;

import cl.levelup.levelupbackend.model.Rol;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record AdminUsuarioRequest(
    @NotNull @Valid RegistroRequest usuario,
    @NotNull(message = "Selecciona un rol válido.") Rol rol
) {}
