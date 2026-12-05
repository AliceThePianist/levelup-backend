package cl.levelup.levelupbackend.service;

import cl.levelup.levelupbackend.dto.AdminPerfilRequest;
import cl.levelup.levelupbackend.dto.AdminUsuarioRequest;
import cl.levelup.levelupbackend.dto.UsuarioResponse;
import cl.levelup.levelupbackend.model.Rol;
import cl.levelup.levelupbackend.model.Usuario;
import cl.levelup.levelupbackend.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class AdminUsuarioService {
    private final UsuarioRepository usuarios;
    private final AuthService auth;

    public AdminUsuarioService(UsuarioRepository usuarios, AuthService auth) {
        this.usuarios = usuarios;
        this.auth = auth;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return usuarios.findAllByOrderByNombreAsc().stream().map(UsuarioResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse consultar(Long id) {
        return UsuarioResponse.de(buscar(id));
    }

    public UsuarioResponse crear(AdminUsuarioRequest solicitud) {
        return auth.registrar(solicitud.usuario(), solicitud.rol());
    }

    @Transactional
    public UsuarioResponse actualizar(Long id, AdminPerfilRequest solicitud) {
        // Serializa los cambios de rol para conservar al menos un administrador.
        var administradores = usuarios.findByRolOrderByIdAsc(Rol.ADMINISTRADOR);
        Usuario usuario = buscar(id);
        if (usuario.getRol() == Rol.ADMINISTRADOR && solicitud.rol() != Rol.ADMINISTRADOR && administradores.size() <= 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Debe permanecer al menos un administrador en el sistema.");
        }
        usuario.setNombre(solicitud.perfil().nombre());
        usuario.setApellido(solicitud.perfil().apellido());
        usuario.setRol(solicitud.rol());
        return UsuarioResponse.de(usuario);
    }

    private Usuario buscar(Long id) {
        return usuarios.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado."));
    }
}
