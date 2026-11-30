package cl.triskeledu.seguridad.jwt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

class ServicioTokenJwtTest {
    private static final String SECRET = "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=";

    @Test
    void emiteYValidaTokenConRol() {
        ServicioTokenJwt servicio = new ServicioTokenJwt(SECRET, 3_600_000);

        TokenEmitido token = servicio.emitir("user-1", "ADMINISTRADOR");
        var authentication = servicio.autenticar(token.accessToken());

        assertEquals("user-1", authentication.getName());
        assertEquals("ROLE_ADMIN", authentication.getAuthorities().iterator().next().getAuthority());
        assertEquals("Bearer", token.tokenType());
        assertEquals(3600, token.expiresIn());
    }

    @Test
    void rechazaTokenAlterado() {
        ServicioTokenJwt servicio = new ServicioTokenJwt(SECRET, 3_600_000);
        String token = servicio.emitir("user-1", "CLIENTE").accessToken();

        assertThrows(JwtException.class, () -> servicio.autenticar(token + "alterado"));
    }
}
