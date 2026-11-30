package cl.triskeledu.seguridad.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import javax.crypto.SecretKey;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.util.StringUtils;

public class ServicioTokenJwt {
    private final SecretKey signingKey;
    private final long expirationMillis;

    public ServicioTokenJwt(String base64Secret, long expirationMillis) {
        if (!StringUtils.hasText(base64Secret)) {
            throw new IllegalStateException("Configure JWT_SECRET con una clave Base64 de al menos 32 bytes.");
        }
        if (expirationMillis <= 0) {
            throw new IllegalStateException("JWT_EXPIRATION_MS debe ser mayor que cero.");
        }
        byte[] keyBytes;
        try {
            keyBytes = Decoders.BASE64.decode(base64Secret);
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException("JWT_SECRET debe estar codificado en Base64.", exception);
        }
        if (keyBytes.length < 32) {
            throw new IllegalStateException("JWT_SECRET debe decodificar a una clave de al menos 32 bytes.");
        }
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        this.expirationMillis = expirationMillis;
    }

    public TokenEmitido emitir(String subject, String role) {
        String normalizedRole = normalizeRole(role);
        Instant issuedAt = Instant.now();
        Instant expiresAt = issuedAt.plusMillis(expirationMillis);
        String token = Jwts.builder()
                .subject(subject)
                .claim("role", normalizedRole)
                .issuedAt(Date.from(issuedAt))
                .expiration(Date.from(expiresAt))
                .signWith(signingKey)
                .compact();
        return new TokenEmitido(token, "Bearer", expirationMillis / 1000);
    }

    public Authentication autenticar(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        String subject = claims.getSubject();
        String role = normalizeRole(claims.get("role", String.class));
        if (!StringUtils.hasText(subject)) {
            throw new JwtException("El token no contiene un sujeto.");
        }
        return new UsernamePasswordAuthenticationToken(
                subject,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_" + role))
        );
    }

    private String normalizeRole(String role) {
        if (!StringUtils.hasText(role)) {
            throw new JwtException("El token no contiene un rol.");
        }
        String normalizedRole = role.toUpperCase(Locale.ROOT);
        if ("ADMINISTRADOR".equals(normalizedRole)) {
            normalizedRole = "ADMIN";
        }
        if (!"ADMIN".equals(normalizedRole) && !"CLIENTE".equals(normalizedRole)) {
            throw new JwtException("El token contiene un rol desconocido.");
        }
        return normalizedRole;
    }
}
