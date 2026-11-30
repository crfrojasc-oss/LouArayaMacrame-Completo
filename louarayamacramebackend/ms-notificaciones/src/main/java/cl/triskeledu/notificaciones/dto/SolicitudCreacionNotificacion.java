package cl.triskeledu.notificaciones.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

public record SolicitudCreacionNotificacion(
        @NotBlank String title,
        @NotBlank String message,
        @NotBlank @Size(max = 20) String type,
        @NotBlank @Size(max = 40) String targetRoute,
        @NotEmpty List<@NotBlank String> userIds
) {
}
