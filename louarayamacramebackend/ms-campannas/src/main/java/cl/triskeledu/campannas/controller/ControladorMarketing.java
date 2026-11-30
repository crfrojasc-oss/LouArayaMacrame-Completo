package cl.triskeledu.campannas.controller;

import cl.triskeledu.campannas.dto.SolicitudCampanna;
import cl.triskeledu.campannas.dto.RespuestaCampanna;
import cl.triskeledu.campannas.dto.RespuestaColeccion;
import cl.triskeledu.campannas.service.ServicioMarketing;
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
@RequestMapping("/api")
public class ControladorMarketing {
    private final ServicioMarketing marketingService;

    public ControladorMarketing(ServicioMarketing marketingService) {
        this.marketingService = marketingService;
    }

    @GetMapping("/campannas")
    public List<RespuestaCampanna> findCampaigns(@RequestParam(required = false) Boolean active) {
        return marketingService.findCampaigns(active);
    }

    @GetMapping("/campannas/{contentId}")
    public RespuestaCampanna findCampaign(@PathVariable String contentId) {
        return marketingService.findCampaign(contentId);
    }

    @PostMapping("/campannas")
    @SecurityRequirement(name = "bearerAuth")
    @ResponseStatus(HttpStatus.CREATED)
    public RespuestaCampanna createCampaign(@Valid @RequestBody SolicitudCampanna request) {
        return marketingService.createCampaign(request);
    }

    @PutMapping("/campannas/{contentId}")
    @SecurityRequirement(name = "bearerAuth")
    public RespuestaCampanna updateCampaign(
            @PathVariable String contentId,
            @Valid @RequestBody SolicitudCampanna request
    ) {
        return marketingService.updateCampaign(contentId, request);
    }

    @DeleteMapping("/campannas/{contentId}")
    @SecurityRequirement(name = "bearerAuth")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCampaign(@PathVariable String contentId) {
        marketingService.deleteCampaign(contentId);
    }

    @GetMapping("/colecciones")
    public List<RespuestaColeccion> findCollections() {
        return marketingService.findCollections();
    }
}
