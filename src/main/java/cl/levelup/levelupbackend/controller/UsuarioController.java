package cl.levelup.levelupbackend.controller;

import cl.levelup.levelupbackend.dto.PerfilRequest;
import cl.levelup.levelupbackend.dto.UsuarioResponse;
import cl.levelup.levelupbackend.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api/usuarios/me")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public UsuarioResponse consultar(Principal principal) {
        return usuarioService.consultar(principal.getName());
    }

    @PutMapping
    public UsuarioResponse actualizar(Principal principal, @Valid @RequestBody PerfilRequest perfil) {
        return usuarioService.actualizar(principal.getName(), perfil);
    }
}
