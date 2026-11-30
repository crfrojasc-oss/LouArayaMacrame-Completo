package cl.triskeledu.notificaciones.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SolicitudProyeccionUsuario(
        @NotBlank @Size(max = 64) String userIdString,
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(min = 5, max = 50) String alias
) {
}
