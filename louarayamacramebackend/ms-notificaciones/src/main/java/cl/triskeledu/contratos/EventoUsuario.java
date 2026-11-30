package cl.triskeledu.contratos;

public record EventoUsuario(
        String eventId,
        String eventType,
        String userIdString,
        String email,
        String alias,
        String role
) {
}
