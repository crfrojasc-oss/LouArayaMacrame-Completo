package cl.triskeledu.campannas.dto;

public record RespuestaColeccion(
        String id,
        String title,
        String subtitle,
        String category,
        int productCount,
        String badgeText
) {
}
