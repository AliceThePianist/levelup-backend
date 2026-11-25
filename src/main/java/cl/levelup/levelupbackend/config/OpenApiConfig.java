package cl.levelup.levelupbackend.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
    info = @Info(title = "API Level-Up Gamer", version = "1.0",
        description = "Catálogo, cuentas y pedidos. Las operaciones privadas requieren un JWT vigente; " +
            "el rol se comprueba en el servidor. Los pedidos no procesan pagos."),
    servers = @Server(url = "/", description = "Mismo servidor que Swagger UI")
)
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT",
    description = "Inicia sesión en /api/auth/login y pega únicamente el token en Authorize, sin el prefijo Bearer.")
public class OpenApiConfig {
}
