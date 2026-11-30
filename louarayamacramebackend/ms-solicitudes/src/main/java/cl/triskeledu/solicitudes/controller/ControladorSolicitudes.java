package cl.triskeledu.solicitudes.controller;

import cl.triskeledu.solicitudes.dto.SolicitudCreacionSolicitud;
import cl.triskeledu.solicitudes.dto.SolicitudPresupuestoSolicitud;
import cl.triskeledu.solicitudes.dto.RespuestaSolicitud;
import cl.triskeledu.solicitudes.dto.SolicitudEstadoSolicitud;
import cl.triskeledu.solicitudes.dto.SolicitudProyeccionUsuario;
import cl.triskeledu.solicitudes.service.ServicioSolicitudes;
import cl.triskeledu.seguridad.jwt.AutorizacionJwt;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/api/solicitudes")
public class ControladorSolicitudes {
    private final ServicioSolicitudes requestService;

    public ControladorSolicitudes(ServicioSolicitudes requestService) {
        this.requestService = requestService;
    }

    @GetMapping
    @SecurityRequirement(name = "bearerAuth")
    public List<RespuestaSolicitud> findAll(
            @RequestParam(required = false) String userIdString,
            Authentication authentication
    ) {
        if (AutorizacionJwt.esAdministrador(authentication)) {
            return requestService.findAll(userIdString);
        }
        String ownerId = authentication.getName();
        if (userIdString != null && !ownerId.equals(userIdString)) {
            AutorizacionJwt.exigirPropietarioOAdministrador(authentication, userIdString);
        }
        return requestService.findAll(ownerId);
    }

    @GetMapping("/{requestId}")
    @SecurityRequirement(name = "bearerAuth")
    public RespuestaSolicitud findById(@PathVariable String requestId, Authentication authentication) {
        RespuestaSolicitud response = requestService.findById(requestId);
        AutorizacionJwt.exigirPropietarioOAdministrador(authentication, response.userId());
        return response;
    }

    @PostMapping
    @SecurityRequirement(name = "bearerAuth")
    @ResponseStatus(HttpStatus.CREATED)
    public RespuestaSolicitud create(
            @Valid @RequestBody SolicitudCreacionSolicitud request,
            Authentication authentication
    ) {
        AutorizacionJwt.exigirPropietarioOAdministrador(authentication, request.userIdString());
        return requestService.create(request);
    }

    @PatchMapping("/{requestId}/estado")
    @SecurityRequirement(name = "bearerAuth")
    public RespuestaSolicitud updateStatus(
            @PathVariable String requestId,
            @Valid @RequestBody SolicitudEstadoSolicitud request
    ) {
        return requestService.updateStatus(requestId, request);
    }

    @PatchMapping("/{requestId}/presupuesto")
    @SecurityRequirement(name = "bearerAuth")
    public RespuestaSolicitud updatePrice(
            @PathVariable String requestId,
            @Valid @RequestBody SolicitudPresupuestoSolicitud request
    ) {
        return requestService.updatePrice(requestId, request);
    }

    @DeleteMapping("/{requestId}")
    @SecurityRequirement(name = "bearerAuth")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String requestId) {
        requestService.delete(requestId);
    }

    @PostMapping("/proyecciones/usuarios")
    @SecurityRequirement(name = "bearerAuth")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void syncUser(@Valid @RequestBody SolicitudProyeccionUsuario request) {
        requestService.syncUserProjection(request);
    }
}
