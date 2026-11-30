package cl.triskeledu.catalogo.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record SolicitudProducto(
        @NotBlank @Size(max = 180) String name,
        @NotBlank @Size(max = 30) String category,
        @NotNull @DecimalMin("0.00") BigDecimal price,
        String description,
        @NotBlank String dimensions,
        @NotBlank String materials,
        boolean isAvailable,
        boolean isCustomOrder,
        @Size(max = 64) String qrCodeId,
        @Size(max = 80) String imageResourceName,
        boolean isFavorite
) {
}
