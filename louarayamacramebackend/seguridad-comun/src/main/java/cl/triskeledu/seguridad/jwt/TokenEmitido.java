package cl.triskeledu.seguridad.jwt;

public record TokenEmitido(String accessToken, String tokenType, long expiresIn) {
}
