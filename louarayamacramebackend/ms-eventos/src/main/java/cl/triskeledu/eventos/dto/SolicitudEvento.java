package cl.triskeledu.eventos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SolicitudEvento(
        @NotBlank @Size(max = 180) String title,
        @NotBlank @Size(max = 180) String locationName,
        @NotBlank String address,
        @NotBlank @Size(max = 80) String city,
        @NotNull Double latitude,
        @NotNull Double longitude,
        @NotBlank @Size(max = 40) String startDate,
        @NotBlank @Size(max = 40) String endDate,
        @NotBlank @Size(max = 80) String schedule,
        @NotBlank @Size(max = 120) String standNumber,
        @NotBlank String description,
        @NotBlank String status,
        @NotBlank @Size(max = 180) String featuredCollection
) {
}
