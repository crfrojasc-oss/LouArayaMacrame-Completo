package cl.triskeledu.catalogo.dto;

import java.math.BigDecimal;

public record RespuestaProducto(
        String id,
        String name,
        String category,
        BigDecimal price,
        String description,
        String dimensions,
        String materials,
        boolean isAvailable,
        boolean isFavorite,
        boolean isCustomOrder,
        String qrCodeId,
        String imageResourceName
) {
}
