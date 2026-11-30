package cl.triskeledu.usuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SolicitudRegistro(
        @NotBlank @Size(min = 5, max = 120) String name,
        @NotBlank @Size(min = 5, max = 50) String alias,
        @NotBlank @Email String email,
        @NotBlank @Pattern(regexp = "^[0-9]{9}$", message = "El teléfono debe tener 9 dígitos") String phone,
        @NotBlank @Size(min = 7, max = 72, message = "La contraseña debe tener más de 6 caracteres") String password,
        @NotBlank @Pattern(regexp = "avatar_1|avatar_2|avatar_3|avatar_4|avatar_admin") String avatarId
) {
}
