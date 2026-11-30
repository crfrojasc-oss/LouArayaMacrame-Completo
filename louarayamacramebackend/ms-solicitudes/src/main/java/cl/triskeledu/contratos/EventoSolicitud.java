package cl.triskeledu.contratos;

public record EventoSolicitud(
        String eventId,
        String eventType,
        String requestId,
        String folio,
        String userIdString,
        String email,
        String alias,
        String status,
        String estimatedPrice
) {
}
