package cl.levelup.levelupbackend.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {

    private static final String EMISOR = "levelup-backend";
    private static final long MAXIMA_SESION_SEGUNDOS = 8 * 60 * 60;

    private final SecretKey clave;
    private final JwtParser parser;
    private final long duracionSegundos;

    public JwtService(
        @Value("${security.jwt.secret}") String secreto,
        @Value("${security.jwt.duracion-segundos}") long duracionSegundos
    ) {
        this.clave = cargarClave(secreto);
        if (duracionSegundos <= 0) {
            throw new IllegalArgumentException("La duración del JWT debe ser mayor que cero.");
        }
        this.duracionSegundos = duracionSegundos;
        this.parser = Jwts.parser()
            .verifyWith(clave)
            .sig().clear().add(Jwts.SIG.HS256).and()
            .requireIssuer(EMISOR)
            .build();
    }

    public String generarToken(Long usuarioId) {
        Instant ahora = Instant.now();
        return crearToken(usuarioId, ahora, ahora);
    }

    public String renovarToken(String token) {
        Long usuarioId = validarToken(token);
        Claims datos = parser.parseSignedClaims(token).getPayload();
        Date emision = datos.getIssuedAt();
        if (emision == null) {
            throw new JwtException("El token debe indicar su fecha de emisión.");
        }
        // Los tokens anteriores a esta etapa usan su emisión como inicio de sesión.
        Long inicioGuardado = datos.get("inicioSesion", Long.class);
        Instant inicio = inicioGuardado == null ? emision.toInstant() : Instant.ofEpochSecond(inicioGuardado);
        Instant ahora = Instant.now();
        if (inicio.isAfter(emision.toInstant()) || emision.toInstant().isAfter(ahora) ||
                !inicio.plusSeconds(MAXIMA_SESION_SEGUNDOS).isAfter(ahora.plusSeconds(1))) {
            throw new JwtException("La sesión requiere un nuevo inicio de sesión.");
        }
        return crearToken(usuarioId, inicio, ahora);
    }

    private String crearToken(Long usuarioId, Instant inicio, Instant ahora) {
        Instant vencimiento = ahora.plusSeconds(duracionSegundos);
        Instant limite = inicio.plusSeconds(MAXIMA_SESION_SEGUNDOS);
        if (vencimiento.isAfter(limite)) vencimiento = limite;
        return Jwts.builder()
            .issuer(EMISOR)
            .subject(usuarioId.toString())
            .id(UUID.randomUUID().toString())
            .claim("inicioSesion", inicio.getEpochSecond())
            .issuedAt(Date.from(ahora))
            .expiration(Date.from(vencimiento))
            .signWith(clave, Jwts.SIG.HS256)
            .compact();
    }

    public Long validarToken(String token) {
        Claims datos = parser.parseSignedClaims(token).getPayload();
        if (datos.getExpiration() == null) {
            throw new JwtException("El token debe tener fecha de expiración.");
        }

        try {
            long usuarioId = Long.parseLong(datos.getSubject());
            if (usuarioId > 0) {
                return usuarioId;
            }
        } catch (NumberFormatException ex) {
            throw new JwtException("El identificador del token es inválido.", ex);
        }
        throw new JwtException("El identificador del token es inválido.");
    }

    public long getDuracionSegundos() {
        return duracionSegundos;
    }

    public long segundosRestantes(String token) {
        long restante = parser.parseSignedClaims(token).getPayload().getExpiration().getTime() - System.currentTimeMillis();
        return Math.max(0, (restante + 999) / 1000);
    }

    private static SecretKey cargarClave(String secreto) {
        byte[] bytes;
        try {
            bytes = Base64.getDecoder().decode(secreto);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("JWT_SECRET debe estar codificado en Base64.");
        }
        if (bytes.length < 32) {
            throw new IllegalArgumentException("JWT_SECRET debe representar al menos 32 bytes.");
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }
}
