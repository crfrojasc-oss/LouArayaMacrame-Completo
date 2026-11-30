package cl.triskeledu.usuarios.controller;

import cl.triskeledu.usuarios.dto.SolicitudInicioSesion;
import cl.triskeledu.usuarios.dto.SolicitudActualizacionPerfil;
import cl.triskeledu.usuarios.dto.SolicitudRegistro;
import cl.triskeledu.usuarios.dto.RespuestaProyeccionUsuario;
import cl.triskeledu.usuarios.dto.RespuestaUsuario;
import cl.triskeledu.usuarios.service.ServicioUsuarios;
import jakarta.validation.Valid;
import java.util.List;
import cl.triskeledu.seguridad.jwt.AutorizacionJwt;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/usuarios")
public class ControladorUsuarios {
    private final ServicioUsuarios userService;

    public ControladorUsuarios(ServicioUsuarios userService) {
        this.userService = userService;
    }

    @PostMapping("/registro")
    @org.springframework.web.bind.annotation.ResponseStatus(HttpStatus.CREATED)
    public RespuestaUsuario register(@Valid @RequestBody SolicitudRegistro request) {
        try {
            return userService.register(request);
        } catch (org.springframework.dao.DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo o alias ya está registrado.", exception);
        }
    }

    @PostMapping("/login")
    public RespuestaUsuario login(@Valid @RequestBody SolicitudInicioSesion request) {
        return userService.login(request);
    }

    @GetMapping("/{userIdString}")
    @SecurityRequirement(name = "bearerAuth")
    public RespuestaUsuario getById(@PathVariable String userIdString, Authentication authentication) {
        AutorizacionJwt.exigirPropietarioOAdministrador(authentication, userIdString);
        return userService.getByStringId(userIdString);
    }

    @GetMapping("/ids")
    @SecurityRequirement(name = "bearerAuth")
    public List<String> findIdsByRole(@org.springframework.web.bind.annotation.RequestParam String role) {
        return userService.findUserIdsByRole(role);
    }

    @GetMapping("/proyecciones")
    @SecurityRequirement(name = "bearerAuth")
    public List<RespuestaProyeccionUsuario> findProjectionsByRole(
            @org.springframework.web.bind.annotation.RequestParam String role
    ) {
        return userService.findUserProjectionsByRole(role);
    }

    @PutMapping("/{userIdString}/perfil")
    @SecurityRequirement(name = "bearerAuth")
    public RespuestaUsuario updateProfile(
            @PathVariable String userIdString,
            @Valid @RequestBody SolicitudActualizacionPerfil request,
            Authentication authentication
    ) {
        AutorizacionJwt.exigirPropietarioOAdministrador(authentication, userIdString);
        return userService.updateProfile(userIdString, request);
    }
}
