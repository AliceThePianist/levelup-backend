package cl.levelup.levelupbackend.controller;

import cl.levelup.levelupbackend.dto.PerfilRequest;
import cl.levelup.levelupbackend.dto.UsuarioResponse;
import cl.levelup.levelupbackend.service.UsuarioService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api/usuarios/me")
@Tag(name = "Mi cuenta", description = "Datos del usuario identificado por su JWT, sin contraseñas.")
@SecurityRequirement(name = "bearerAuth")
@ApiResponses(@ApiResponse(responseCode = "401", description = "JWT ausente, inválido o vencido", content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))))
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    @Operation(summary = "Consultar mi perfil", responses = @ApiResponse(responseCode = "200", description = "Perfil actual y beneficio Duoc"))
    public UsuarioResponse consultar(Principal principal) {
        return usuarioService.consultar(principal.getName());
    }

    @PutMapping
    @Operation(summary = "Actualizar mi nombre y apellido", description = "No permite cambiar ID, rol, correo, RUT ni contraseña.",
        responses = {@ApiResponse(responseCode = "200", description = "Perfil actualizado"),
            @ApiResponse(responseCode = "400", description = "Nombre o apellido inválidos", content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))})
    public UsuarioResponse actualizar(Principal principal, @Valid @RequestBody PerfilRequest perfil) {
        return usuarioService.actualizar(principal.getName(), perfil);
    }
}
