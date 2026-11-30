package cl.triskeledu.campannas.service;

import cl.triskeledu.contratos.EventoCampanna;
import cl.triskeledu.contratos.UsuarioProyeccionEvento;
import cl.triskeledu.campannas.dto.SolicitudCampanna;
import cl.triskeledu.campannas.dto.RespuestaCampanna;
import cl.triskeledu.campannas.dto.RespuestaColeccion;
import cl.triskeledu.campannas.exception.ExcepcionApi;
import cl.triskeledu.campannas.model.ColeccionEntidad;
import cl.triskeledu.campannas.model.ContenidoMarketingEntidad;
import cl.triskeledu.campannas.model.ProgramacionMarketingEntidad;
import cl.triskeledu.campannas.repository.RepositorioColecciones;
import cl.triskeledu.campannas.repository.RepositorioContenidoMarketing;
import cl.triskeledu.campannas.repository.RepositorioProgramacionMarketing;
import cl.triskeledu.campannas.cliente.ClienteUsuariosFeign;
import cl.triskeledu.campannas.mensajeria.PublicadorKafka;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ServicioMarketing {
    private static final Set<String> CATEGORIES = Set.of("Matrimonios", "Festivales", "Interiores");
    private final RepositorioContenidoMarketing contentRepository;
    private final RepositorioProgramacionMarketing scheduleRepository;
    private final RepositorioColecciones collectionRepository;
    private final ClienteUsuariosFeign usersClient;
    private final PublicadorKafka publicadorKafka;

    public ServicioMarketing(
            RepositorioContenidoMarketing contentRepository,
            RepositorioProgramacionMarketing scheduleRepository,
            RepositorioColecciones collectionRepository,
            ClienteUsuariosFeign usersClient,
            PublicadorKafka publicadorKafka
    ) {
        this.contentRepository = contentRepository;
        this.scheduleRepository = scheduleRepository;
        this.collectionRepository = collectionRepository;
        this.usersClient = usersClient;
        this.publicadorKafka = publicadorKafka;
    }

    @Transactional(readOnly = true)
    public List<RespuestaCampanna> findCampaigns(Boolean activeOnly) {
        List<ContenidoMarketingEntidad> campaigns = contentRepository.findAllByContentTypeOrderByTitleAsc("CAMPAIGN");
        return campaigns.stream()
                .filter(content -> activeOnly == null
                        || scheduleRepository.findById(content.getContentId()).map(ProgramacionMarketingEntidad::getActive)
                        .map(active -> active.equals(activeOnly)).orElse(false))
                .map(content -> toCampaignResponse(content, false, false, "No se solicitó el envío de notificaciones."))
                .toList();
    }

    @Transactional(readOnly = true)
    public RespuestaCampanna findCampaign(String contentId) {
        ContenidoMarketingEntidad content = findContent(contentId, "CAMPAIGN");
        return toCampaignResponse(content, false, false, "No se solicitó el envío de notificaciones.");
    }

    @Transactional
    public RespuestaCampanna createCampaign(SolicitudCampanna request) {
        ContenidoMarketingEntidad content = new ContenidoMarketingEntidad();
        content.setContentId("camp_" + UUID.randomUUID());
        content.setContentType("CAMPAIGN");
        return saveCampaign(content, request);
    }

    @Transactional
    public RespuestaCampanna updateCampaign(String contentId, SolicitudCampanna request) {
        return saveCampaign(findContent(contentId, "CAMPAIGN"), request);
    }

    @Transactional
    public void deleteCampaign(String contentId) {
        contentRepository.delete(findContent(contentId, "CAMPAIGN"));
    }

    @Transactional(readOnly = true)
    public List<RespuestaColeccion> findCollections() {
        return contentRepository.findAllByContentTypeOrderByTitleAsc("COLLECTION").stream()
                .map(content -> {
                    ColeccionEntidad collection = collectionRepository.findById(content.getContentId())
                            .orElseThrow(() -> new ExcepcionApi(HttpStatus.INTERNAL_SERVER_ERROR, "La colección está incompleta."));
                    ProgramacionMarketingEntidad schedule = scheduleRepository.findById(content.getContentId())
                            .orElseThrow(() -> new ExcepcionApi(HttpStatus.INTERNAL_SERVER_ERROR, "La colección está incompleta."));
                    return new RespuestaColeccion(
                            content.getContentId(), content.getTitle(), content.getSubtitle(), content.getCategory(),
                            collection.getProductCount(), schedule.getBadgeText()
                    );
                })
                .toList();
    }

    private RespuestaCampanna saveCampaign(ContenidoMarketingEntidad content, SolicitudCampanna request) {
        if (!CATEGORIES.contains(request.category().trim())) {
            throw new ExcepcionApi(HttpStatus.BAD_REQUEST, "La categoría debe ser Matrimonios, Festivales o Interiores.");
        }
        content.setTitle(request.title().trim());
        content.setSubtitle(request.subtitle().trim());
        content.setCategory(request.category().trim());
        content = contentRepository.saveAndFlush(content);

        ProgramacionMarketingEntidad schedule = scheduleRepository.findById(content.getContentId())
                .orElseGet(ProgramacionMarketingEntidad::new);
        schedule.setContent(content);
        schedule.setStartDate(request.startDate().trim());
        schedule.setEndDate(request.endDate().trim());
        schedule.setActive(request.isActive() == null || request.isActive());
        schedule.setBadgeText(request.badgeText() == null || request.badgeText().isBlank()
                ? "Promoción Especial"
                : request.badgeText().trim());
        scheduleRepository.save(schedule);
        boolean notificationSent = false;
        String notificationMessage = "No se solicitó el envío de notificaciones.";
        if (request.sendPush()) {
            List<UsuarioProyeccionEvento> users = usersClient.buscarProyeccionesPorRol("CLIENTE").stream()
                    .map(user -> new UsuarioProyeccionEvento(user.id(), user.email(), user.alias()))
                    .distinct()
                    .toList();
            if (users.isEmpty()) {
                notificationMessage = "Campaña guardada, pero no hay clientes registrados para notificar.";
            } else {
                String eventId = UUID.randomUUID().toString();
                publicadorKafka.publicar(
                        "campannas.eventos",
                        content.getContentId(),
                        new EventoCampanna(
                                eventId,
                                "CAMPANNA_PUBLICADA",
                                content.getContentId(),
                                content.getTitle(),
                                content.getSubtitle(),
                                users
                        )
                );
                notificationSent = true;
                notificationMessage = "Notificación encolada en Kafka para " + users.size() + " clientes.";
            }
        }
        return toCampaignResponse(content, request.sendPush(), notificationSent, notificationMessage);
    }

    private ContenidoMarketingEntidad findContent(String id, String type) {
        ContenidoMarketingEntidad content = contentRepository.findById(id)
                .orElseThrow(() -> new ExcepcionApi(HttpStatus.NOT_FOUND, "Campaña no encontrada."));
        if (!type.equals(content.getContentType())) {
            throw new ExcepcionApi(HttpStatus.NOT_FOUND, "Campaña no encontrada.");
        }
        return content;
    }

    private RespuestaCampanna toCampaignResponse(
            ContenidoMarketingEntidad content,
            boolean notificationRequested,
            boolean notificationSent,
            String notificationMessage
    ) {
        ProgramacionMarketingEntidad schedule = scheduleRepository.findById(content.getContentId())
                .orElseThrow(() -> new ExcepcionApi(HttpStatus.INTERNAL_SERVER_ERROR, "La campaña está incompleta."));
        return new RespuestaCampanna(
                content.getContentId(), content.getTitle(), content.getSubtitle(), content.getCategory(),
                schedule.getStartDate(), schedule.getEndDate(), Boolean.TRUE.equals(schedule.getActive()),
                schedule.getBadgeText(), notificationRequested, notificationSent, notificationMessage
        );
    }
}
