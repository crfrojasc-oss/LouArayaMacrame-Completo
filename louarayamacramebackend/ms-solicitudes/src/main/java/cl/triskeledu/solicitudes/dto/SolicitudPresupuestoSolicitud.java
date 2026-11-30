package cl.triskeledu.solicitudes.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record SolicitudPresupuestoSolicitud(@NotNull @DecimalMin("0.00") BigDecimal estimatedPrice) {
}
