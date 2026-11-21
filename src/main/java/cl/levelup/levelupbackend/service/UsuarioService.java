package cl.levelup.levelupbackend.service;

import cl.levelup.levelupbackend.dto.PerfilRequest;
import cl.levelup.levelupbackend.dto.UsuarioResponse;
import cl.levelup.levelupbackend.model.Usuario;
import cl.levelup.levelupbackend.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public UsuarioResponse consultar(String correo) {
        return UsuarioResponse.de(buscar(correo));
    }

    @Transactional
    public UsuarioResponse actualizar(String correo, PerfilRequest perfil) {
        Usuario usuario = buscar(correo);
        usuario.setNombre(perfil.nombre());
        usuario.setApellido(perfil.apellido());
        return UsuarioResponse.de(usuario);
    }

    private Usuario buscar(String correo) {
        return usuarioRepository.findByCorreoIgnoreCase(correo)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }
}
