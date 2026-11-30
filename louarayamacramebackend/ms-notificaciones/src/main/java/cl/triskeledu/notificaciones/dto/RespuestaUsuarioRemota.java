package cl.triskeledu.notificaciones.dto;

public record RespuestaUsuarioRemota(
        String id,
        String name,
        String alias,
        String email,
        String phone,
        String role,
        String avatarId,
        Long avatarColorHex,
        String accessToken,
        String tokenType,
        Long expiresIn
) {
}
