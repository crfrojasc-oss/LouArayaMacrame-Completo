package cl.triskeledu.eventos.dto;

public record RespuestaEvento(
        String id,
        String title,
        String locationName,
        String address,
        String city,
        double latitude,
        double longitude,
        String startDate,
        String endDate,
        String schedule,
        String standNumber,
        String description,
        String status,
        String featuredCollection
) {
}
