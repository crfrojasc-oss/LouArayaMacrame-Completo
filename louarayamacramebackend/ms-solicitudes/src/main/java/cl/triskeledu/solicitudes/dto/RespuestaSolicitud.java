package cl.triskeledu.solicitudes.dto;

import java.math.BigDecimal;

public record RespuestaSolicitud(
        String id,
        String folio,
        String userId,
        String userAlias,
        String eventType,
        String dimensions,
        String materialPreference,
        String colorPalette,
        String requiredDate,
        String comments,
        String status,
        String createdAt,
        BigDecimal estimatedPrice
) {
}
