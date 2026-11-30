package cl.triskeledu.notificaciones.controller;

import cl.triskeledu.notificaciones.dto.SolicitudCreacionNotificacion;
import cl.triskeledu.notificaciones.dto.RespuestaNotificacion;
import cl.triskeledu.notificaciones.dto.SolicitudProyeccionUsuario;
import cl.triskeledu.notificaciones.service.ServicioNotificaciones;
import cl.triskeledu.seguridad.jwt.AutorizacionJwt;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notificaciones")
public class ControladorNotificaciones {
    private final ServicioNotificaciones notificationService;

    public ControladorNotificaciones(ServicioNotificaciones notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    @SecurityRequirement(name = "bearerAuth")
    public List<RespuestaNotificacion> findForUser(
            @RequestParam String userIdString,
            Authentication authentication
    ) {
        AutorizacionJwt.exigirPropietarioOAdministrador(authentication, userIdString);
        return notificationService.findForUser(userIdString);
    }

    @PostMapping
    @SecurityRequirement(name = "bearerAuth")
    @ResponseStatus(HttpStatus.CREATED)
    public RespuestaNotificacion create(@Valid @RequestBody SolicitudCreacionNotificacion request) {
        return notificationService.create(request);
    }

    @PatchMapping("/{notificationId}/leida")
    @SecurityRequirement(name = "bearerAuth")
    public RespuestaNotificacion markRead(
            @PathVariable String notificationId,
            @RequestParam String userIdString,
            Authentication authentication
    ) {
        AutorizacionJwt.exigirPropietarioOAdministrador(authentication, userIdString);
        return notificationService.markRead(notificationId, userIdString);
    }

    @PatchMapping("/leidas")
    @SecurityRequirement(name = "bearerAuth")
    public Map<String, Integer> markAllRead(
            @RequestParam String userIdString,
            Authentication authentication
    ) {
        AutorizacionJwt.exigirPropietarioOAdministrador(authentication, userIdString);
        return Map.of("updated", notificationService.markAllRead(userIdString));
    }

    @PostMapping("/proyecciones/usuarios")
    @SecurityRequirement(name = "bearerAuth")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void syncUser(@Valid @RequestBody SolicitudProyeccionUsuario request) {
        notificationService.syncUserProjection(request);
    }
}
