package cl.levelup.levelupbackend.controller;

import cl.levelup.levelupbackend.dto.AuthResponse;
import cl.levelup.levelupbackend.dto.LoginRequest;
import cl.levelup.levelupbackend.dto.RegistroRequest;
import cl.levelup.levelupbackend.dto.UsuarioResponse;
import cl.levelup.levelupbackend.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpHeaders;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.security.Principal;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticación", description = "Registro público de clientes e inicio de sesión con BCrypt y JWT.")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar un cliente", description = "Requiere mayoría de edad y correo único. " +
        "El rol siempre es CLIENTE. Duoc obtiene un 20% de descuento; no se devuelve la contraseña.",
        responses = {@ApiResponse(responseCode = "201", description = "Cliente registrado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o menor de edad", content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
            @ApiResponse(responseCode = "409", description = "Correo ya registrado", content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))})
    public UsuarioResponse registrar(@Valid @RequestBody RegistroRequest solicitud) {
        return authService.registrar(solicitud);
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión", description = "Devuelve token, tipo Bearer, vigencia en segundos y perfil. " +
        "Usa una cuenta existente y copia el token en Authorize.",
        responses = {@ApiResponse(responseCode = "200", description = "Credenciales válidas"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
            @ApiResponse(responseCode = "401", description = "Correo o contraseña incorrectos", content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))})
    public AuthResponse iniciarSesion(@Valid @RequestBody LoginRequest solicitud) {
        return authService.iniciarSesion(solicitud);
    }

    @PostMapping("/renovar")
    @Operation(summary = "Renovar un JWT vigente", description = "Requiere Authorize con un token aún válido. " +
        "Emite otro JWT de hasta una hora, conservando un límite total de sesión de ocho horas. " +
        "No recupera tokens vencidos ni revoca el anterior; al vencer debes iniciar sesión. No requiere cuerpo.",
        security = @SecurityRequirement(name = "bearerAuth"), responses = {
            @ApiResponse(responseCode = "200", description = "Nuevo token y perfil actual"),
            @ApiResponse(responseCode = "401", description = "Token inválido, vencido o sesión de ocho horas agotada", content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))})
    public AuthResponse renovarSesion(Principal principal,
        @Parameter(hidden = true) @RequestHeader(HttpHeaders.AUTHORIZATION) String autorizacion) {
        return authService.renovarSesion(principal.getName(), autorizacion.substring("Bearer ".length()));
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> solicitudInvalida() {
        return Map.of("mensaje", "Revisa los datos enviados.");
    }
}
