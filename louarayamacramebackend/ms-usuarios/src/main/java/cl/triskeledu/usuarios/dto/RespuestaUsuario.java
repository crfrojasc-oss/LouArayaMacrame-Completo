package cl.triskeledu.usuarios.dto;

public record RespuestaUsuario(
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
