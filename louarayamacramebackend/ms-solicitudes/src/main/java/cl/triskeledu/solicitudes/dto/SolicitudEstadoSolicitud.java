package cl.triskeledu.solicitudes.dto;

import jakarta.validation.constraints.NotBlank;

public record SolicitudEstadoSolicitud(@NotBlank String status) {
}
