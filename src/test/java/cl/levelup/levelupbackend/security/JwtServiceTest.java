package cl.levelup.levelupbackend.security;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Base64;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTest {

    @Test
    void renuevaSoloTokensVigentesYConservaElLimiteTotalDeSesion() {
        var clave = Jwts.SIG.HS256.key().build();
        var jwt = new JwtService(Base64.getEncoder().encodeToString(clave.getEncoded()), 3600);
        String original = jwt.generarToken(42L);
        String renovado = jwt.renovarToken(original);
        assertNotEquals(original, renovado);
        assertEquals(42L, jwt.validarToken(renovado));
        assertTrue(jwt.segundosRestantes(renovado) > 0 && jwt.segundosRestantes(renovado) <= 3600);

        Instant ahora = Instant.ofEpochSecond(Instant.now().getEpochSecond());
        Instant inicio = ahora.minusSeconds(8 * 3600 - 60);
        String cercanoAlLimite = Jwts.builder().issuer("levelup-backend").subject("42")
            .claim("inicioSesion", inicio.getEpochSecond()).issuedAt(Date.from(ahora.minusSeconds(30)))
            .expiration(Date.from(ahora.plusSeconds(30))).signWith(clave).compact();
        var datos = Jwts.parser().verifyWith(clave).build().parseSignedClaims(jwt.renovarToken(cercanoAlLimite)).getPayload();
        assertEquals(Date.from(inicio.plusSeconds(8 * 3600)), datos.getExpiration());
        assertEquals(inicio.getEpochSecond(), datos.get("inicioSesion", Long.class));

        String sesionAgotada = Jwts.builder().issuer("levelup-backend").subject("42")
            .claim("inicioSesion", ahora.minusSeconds(8 * 3600 + 1).getEpochSecond())
            .issuedAt(Date.from(ahora.minusSeconds(30))).expiration(Date.from(ahora.plusSeconds(30)))
            .signWith(clave).compact();
        String vencido = Jwts.builder().issuer("levelup-backend").subject("42")
            .issuedAt(Date.from(ahora.minusSeconds(120))).expiration(Date.from(ahora.minusSeconds(60)))
            .signWith(clave).compact();
        assertThrows(JwtException.class, () -> jwt.renovarToken(sesionAgotada));
        assertThrows(JwtException.class, () -> jwt.renovarToken(vencido));
        assertThrows(JwtException.class, () -> jwt.renovarToken("token-invalido"));
    }

    @Test
    void validaFirmaEmisorYExpiracion() {
        var clave = Jwts.SIG.HS256.key().build();
        var jwt = new JwtService(Base64.getEncoder().encodeToString(clave.getEncoded()), 3600);

        assertEquals(42L, jwt.validarToken(jwt.generarToken(42L)));

        var otraClave = Jwts.SIG.HS256.key().build();
        var otroJwt = new JwtService(Base64.getEncoder().encodeToString(otraClave.getEncoded()), 3600);
        assertThrows(JwtException.class, () -> jwt.validarToken(otroJwt.generarToken(42L)));

        var vencido = Jwts.builder().issuer("levelup-backend").subject("42")
            .expiration(Date.from(Instant.now().minusSeconds(60))).signWith(clave).compact();
        var sinVencimiento = Jwts.builder().issuer("levelup-backend").subject("42")
            .signWith(clave).compact();
        var otroEmisor = Jwts.builder().issuer("otra-api").subject("42")
            .expiration(Date.from(Instant.now().plusSeconds(60))).signWith(clave).compact();
        assertThrows(JwtException.class, () -> jwt.validarToken(vencido));
        assertThrows(JwtException.class, () -> jwt.validarToken(sinVencimiento));
        assertThrows(JwtException.class, () -> jwt.validarToken(otroEmisor));
    }
}
