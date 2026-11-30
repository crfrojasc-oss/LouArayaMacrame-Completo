package cl.triskeledu.eventos.controller;

import cl.triskeledu.eventos.dto.SolicitudEvento;
import cl.triskeledu.eventos.dto.RespuestaEvento;
import cl.triskeledu.eventos.service.ServicioEventos;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/eventos")
public class ControladorEventos {
    private final ServicioEventos eventService;

    public ControladorEventos(ServicioEventos eventService) {
        this.eventService = eventService;
    }

    @GetMapping
    public List<RespuestaEvento> findAll(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String q
    ) {
        return eventService.findAll(city, status, q);
    }

    @GetMapping("/{eventId}")
    public RespuestaEvento findById(@PathVariable String eventId) {
        return eventService.findById(eventId);
    }

    @PostMapping
    @SecurityRequirement(name = "bearerAuth")
    @ResponseStatus(HttpStatus.CREATED)
    public RespuestaEvento create(@Valid @RequestBody SolicitudEvento request) {
        return eventService.create(request);
    }

    @PutMapping("/{eventId}")
    @SecurityRequirement(name = "bearerAuth")
    public RespuestaEvento update(@PathVariable String eventId, @Valid @RequestBody SolicitudEvento request) {
        return eventService.update(eventId, request);
    }

    @DeleteMapping("/{eventId}")
    @SecurityRequirement(name = "bearerAuth")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String eventId) {
        eventService.delete(eventId);
    }
}
