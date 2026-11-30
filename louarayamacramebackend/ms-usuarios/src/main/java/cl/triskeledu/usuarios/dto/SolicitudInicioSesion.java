package cl.triskeledu.usuarios.dto;

import jakarta.validation.constraints.NotBlank;

public record SolicitudInicioSesion(
        @NotBlank String emailOrAlias,
        @NotBlank String password
) {
}
