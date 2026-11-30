package cl.triskeledu.usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SolicitudActualizacionPerfil(
        @NotBlank @Size(min = 5, max = 120) String name,
        @NotBlank @Size(min = 5, max = 50) String alias,
        @NotBlank @Pattern(
                regexp = "^(?:[0-9]{9}|\\+56 9 [0-9]{4} [0-9]{4})$",
                message = "El teléfono debe tener 9 dígitos o el formato +56 9 XXXX XXXX"
        ) String phone,
        @NotBlank @Pattern(regexp = "avatar_1|avatar_2|avatar_3|avatar_4|avatar_admin") String avatarId
) {
}
