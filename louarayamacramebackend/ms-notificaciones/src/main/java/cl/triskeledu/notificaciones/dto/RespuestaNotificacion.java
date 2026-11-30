package cl.triskeledu.notificaciones.dto;

public record RespuestaNotificacion(
        String id,
        String userIdString,
        String title,
        String message,
        String date,
        String type,
        boolean isRead,
        String targetRoute
) {
}
