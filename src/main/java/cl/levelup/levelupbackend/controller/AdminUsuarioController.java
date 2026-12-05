package cl.levelup.levelupbackend.controller;

import cl.levelup.levelupbackend.dto.AdminPerfilRequest;
import cl.levelup.levelupbackend.dto.AdminUsuarioRequest;
import cl.levelup.levelupbackend.dto.UsuarioResponse;
import cl.levelup.levelupbackend.service.AdminUsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/admin/usuarios")
@Tag(name = "Administración de usuarios", description = "Solo ADMINISTRADOR. No se exponen contraseñas ni se eliminan cuentas.")
@SecurityRequirement(name = "bearerAuth")
@ApiResponses({@ApiResponse(responseCode = "401", description = "Se requiere iniciar sesión"),
    @ApiResponse(responseCode = "403", description = "Se requiere ADMINISTRADOR")})
public class AdminUsuarioController {
    private final AdminUsuarioService usuarios;

    public AdminUsuarioController(AdminUsuarioService usuarios) { this.usuarios = usuarios; }

    @GetMapping
    @Operation(summary = "Listar usuarios sin contraseñas")
    public List<UsuarioResponse> listar() { return usuarios.listar(); }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar un usuario", responses = @ApiResponse(responseCode = "404", description = "Usuario inexistente"))
    public UsuarioResponse consultar(@PathVariable Long id) { return usuarios.consultar(id); }

    @PostMapping
    @Operation(summary = "Crear un usuario y asignar su rol", description = "Aplica las validaciones del registro y BCrypt.", responses = {
        @ApiResponse(responseCode = "201", description = "Usuario creado"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos"),
        @ApiResponse(responseCode = "409", description = "Correo duplicado")})
    public ResponseEntity<UsuarioResponse> crear(@Valid @RequestBody AdminUsuarioRequest solicitud) {
        var usuario = usuarios.crear(solicitud);
        return ResponseEntity.created(URI.create("/api/admin/usuarios/" + usuario.id())).body(usuario);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar nombre apellido y rol", description = "Conserva correo, RUT, fecha de nacimiento y contraseña. No permite degradar al último administrador.", responses = {
        @ApiResponse(responseCode = "200", description = "Usuario actualizado"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos"),
        @ApiResponse(responseCode = "404", description = "Usuario inexistente"),
        @ApiResponse(responseCode = "409", description = "Último administrador")})
    public UsuarioResponse actualizar(@PathVariable Long id, @Valid @RequestBody AdminPerfilRequest solicitud) {
        return usuarios.actualizar(id, solicitud);
    }
}
