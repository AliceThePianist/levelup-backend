package cl.levelup.levelupbackend.dto;

import cl.levelup.levelupbackend.model.Rol;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record AdminPerfilRequest(
    @NotNull @Valid PerfilRequest perfil,
    @NotNull(message = "Selecciona un rol válido.") Rol rol
) {}
