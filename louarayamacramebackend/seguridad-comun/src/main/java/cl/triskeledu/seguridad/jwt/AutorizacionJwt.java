package cl.triskeledu.seguridad.jwt;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;

public final class AutorizacionJwt {
    private AutorizacionJwt() {
    }

    public static boolean esAdministrador(Authentication authentication) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
    }

    public static void exigirPropietarioOAdministrador(Authentication authentication, String userIdString) {
        if (!esAdministrador(authentication)
                && (authentication == null || !authentication.getName().equals(userIdString))) {
            throw new AccessDeniedException("No puedes acceder a datos de otro usuario.");
        }
    }
}
