package cl.triskeledu.campannas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SolicitudCampanna(
        @NotBlank @Size(max = 180) String title,
        @NotBlank String subtitle,
        @NotBlank @Size(max = 40) String category,
        @NotBlank @Size(max = 40) String startDate,
        @NotBlank @Size(max = 40) String endDate,
        @Size(max = 100) String badgeText,
        Boolean isActive,
        boolean sendPush
) {
}
