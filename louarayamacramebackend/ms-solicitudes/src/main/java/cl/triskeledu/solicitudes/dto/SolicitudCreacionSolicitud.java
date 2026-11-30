package cl.triskeledu.solicitudes.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record SolicitudCreacionSolicitud(
        @NotBlank @Size(max = 64) String userIdString,
        @NotBlank @Email @Size(max = 254) String userEmail,
        @NotBlank @Size(min = 5, max = 50) String userAlias,
        @NotBlank @Size(max = 80) String eventType,
        @NotBlank String dimensions,
        @NotBlank String materialPreference,
        @NotBlank String colorPalette,
        @NotBlank @Size(max = 100) String requiredDate,
        String comments,
        @DecimalMin("0.00") BigDecimal estimatedPrice
) {
}
