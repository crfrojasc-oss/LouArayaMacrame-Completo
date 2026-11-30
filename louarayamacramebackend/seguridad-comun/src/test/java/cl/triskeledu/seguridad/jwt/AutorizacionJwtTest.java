package cl.triskeledu.seguridad.jwt;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import java.util.List;

class AutorizacionJwtTest {
    @Test
    void permiteAlPropietarioYAlAdministradorPeroNoAOtroCliente() {
        var client = new UsernamePasswordAuthenticationToken(
                "cliente-1", null, List.of(new SimpleGrantedAuthority("ROLE_CLIENTE"))
        );
        var admin = new UsernamePasswordAuthenticationToken(
                "admin-1", null, List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
        );

        assertDoesNotThrow(() -> AutorizacionJwt.exigirPropietarioOAdministrador(client, "cliente-1"));
        assertThrows(AccessDeniedException.class,
                () -> AutorizacionJwt.exigirPropietarioOAdministrador(client, "cliente-2"));
        assertDoesNotThrow(() -> AutorizacionJwt.exigirPropietarioOAdministrador(admin, "cliente-2"));
    }
}
