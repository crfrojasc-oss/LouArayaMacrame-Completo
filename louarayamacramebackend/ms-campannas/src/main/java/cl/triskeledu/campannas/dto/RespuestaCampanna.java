package cl.triskeledu.campannas.dto;

public record RespuestaCampanna(
        String id,
        String title,
        String subtitle,
        String category,
        String startDate,
        String endDate,
        boolean isActive,
        String badgeText,
        boolean notificationRequested,
        boolean notificationSent,
        String notificationMessage
) {
}
