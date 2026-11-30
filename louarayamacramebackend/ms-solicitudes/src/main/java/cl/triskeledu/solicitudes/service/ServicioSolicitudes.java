package cl.triskeledu.solicitudes.service;

import cl.triskeledu.contratos.EventoSolicitud;
import cl.triskeledu.solicitudes.dto.SolicitudCreacionSolicitud;
import cl.triskeledu.solicitudes.dto.SolicitudPresupuestoSolicitud;
import cl.triskeledu.solicitudes.dto.RespuestaSolicitud;
import cl.triskeledu.solicitudes.dto.SolicitudEstadoSolicitud;
import cl.triskeledu.solicitudes.dto.SolicitudProyeccionUsuario;
import cl.triskeledu.solicitudes.dto.RespuestaUsuarioRemota;
import cl.triskeledu.solicitudes.exception.ExcepcionApi;
import cl.triskeledu.solicitudes.model.SolicitudEntidad;
import cl.triskeledu.solicitudes.model.SeguimientoSolicitudEntidad;
import cl.triskeledu.solicitudes.model.EspecificacionesSolicitudEntidad;
import cl.triskeledu.solicitudes.model.ProyeccionUsuarioEntidad;
import cl.triskeledu.solicitudes.repository.RepositorioSeguimientoSolicitudes;
import cl.triskeledu.solicitudes.repository.RepositorioSolicitudes;
import cl.triskeledu.solicitudes.repository.RepositorioEspecificacionesSolicitud;
import cl.triskeledu.solicitudes.repository.RepositorioProyeccionesUsuarios;
import cl.triskeledu.solicitudes.cliente.ClienteUsuariosFeign;
import cl.triskeledu.solicitudes.mensajeria.PublicadorKafka;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ServicioSolicitudes {
    private static final List<String> STATUSES = List.of("Pendiente", "En Revisión", "Aprobada", "En Confección", "Finalizada");
    private static final List<String> EVENT_TYPES = List.of("Matrimonio", "Festival", "Hogar / Decoración", "Otro");

    private final RepositorioProyeccionesUsuarios userRepository;
    private final RepositorioSolicitudes requestRepository;
    private final RepositorioEspecificacionesSolicitud specsRepository;
    private final RepositorioSeguimientoSolicitudes progressRepository;
    private final ClienteUsuariosFeign usersClient;
    private final PublicadorKafka publicadorKafka;

    public ServicioSolicitudes(
            RepositorioProyeccionesUsuarios userRepository,
            RepositorioSolicitudes requestRepository,
            RepositorioEspecificacionesSolicitud specsRepository,
            RepositorioSeguimientoSolicitudes progressRepository,
            ClienteUsuariosFeign usersClient,
            PublicadorKafka publicadorKafka
    ) {
        this.userRepository = userRepository;
        this.requestRepository = requestRepository;
        this.specsRepository = specsRepository;
        this.progressRepository = progressRepository;
        this.usersClient = usersClient;
        this.publicadorKafka = publicadorKafka;
    }

    @Transactional(readOnly = true)
    public List<RespuestaSolicitud> findAll(String userIdString) {
        List<SolicitudEntidad> requests = userIdString == null || userIdString.isBlank()
                ? requestRepository.findAllByOrderByFolioDesc()
                : requestRepository.findAllByUserIdStringOrderByFolioDesc(userIdString);
        return requests.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public RespuestaSolicitud findById(String requestId) {
        return toResponse(findRequest(requestId));
    }

    @Transactional
    public RespuestaSolicitud create(SolicitudCreacionSolicitud request) {
        if (!EVENT_TYPES.contains(request.eventType())) {
            throw new ExcepcionApi(HttpStatus.BAD_REQUEST, "El tipo de evento no es válido.");
        }
        RespuestaUsuarioRemota remoteUser = usersClient.buscarPorId(request.userIdString());
        ProyeccionUsuarioEntidad user = syncUserProjection(new SolicitudProyeccionUsuario(
                remoteUser.id(), remoteUser.email(), remoteUser.alias()
        ));
        String requestId = "req_" + UUID.randomUUID();
        SolicitudEntidad entity = new SolicitudEntidad();
        entity.setRequestId(requestId);
        entity.setFolio("COT-" + LocalDate.now().getYear() + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase(Locale.ROOT));
        entity.setUserIdString(user.getUserIdString());
        entity.setUserAlias(user.getAlias());
        entity.setEstimatedPrice(request.estimatedPrice() == null ? java.math.BigDecimal.ZERO : request.estimatedPrice());
        entity = requestRepository.save(entity);

        EspecificacionesSolicitudEntidad specs = new EspecificacionesSolicitudEntidad();
        specs.setRequest(entity);
        specs.setEventType(request.eventType());
        specs.setDimensions(request.dimensions().trim());
        specs.setMaterialPreference(request.materialPreference().trim());
        specs.setColorPalette(request.colorPalette().trim());
        specsRepository.save(specs);

        SeguimientoSolicitudEntidad progress = new SeguimientoSolicitudEntidad();
        progress.setRequest(entity);
        progress.setRequiredDate(request.requiredDate().trim());
        progress.setComments(request.comments() == null ? "" : request.comments().trim());
        progress.setStatus("Pendiente");
        progress.setCreatedAt(LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.forLanguageTag("es-CL"))));
        progressRepository.save(progress);
        RespuestaSolicitud response = toResponse(entity);
        publicarEventoSolicitud("SOLICITUD_CREADA", entity, progress.getStatus());
        return response;
    }

    @Transactional
    public RespuestaSolicitud updateStatus(String requestId, SolicitudEstadoSolicitud request) {
        if (!STATUSES.contains(request.status())) {
            throw new ExcepcionApi(HttpStatus.BAD_REQUEST, "El estado de la solicitud no es válido.");
        }
        SolicitudEntidad entity = findRequest(requestId);
        SeguimientoSolicitudEntidad progress = findProgress(requestId);
        progress.setStatus(request.status());
        progressRepository.save(progress);
        publicarEventoSolicitud("ESTADO_ACTUALIZADO", entity, progress.getStatus());
        return toResponse(entity);
    }

    @Transactional
    public RespuestaSolicitud updatePrice(String requestId, SolicitudPresupuestoSolicitud request) {
        SolicitudEntidad entity = findRequest(requestId);
        entity.setEstimatedPrice(request.estimatedPrice());
        entity = requestRepository.save(entity);
        publicarEventoSolicitud("PRESUPUESTO_ACTUALIZADO", entity, findProgress(requestId).getStatus());
        return toResponse(entity);
    }

    @Transactional
    public void delete(String requestId) {
        requestRepository.delete(findRequest(requestId));
    }

    @Transactional
    public ProyeccionUsuarioEntidad syncUserProjection(SolicitudProyeccionUsuario request) {
        ProyeccionUsuarioEntidad projection = userRepository.findById(request.userIdString())
                .orElseGet(ProyeccionUsuarioEntidad::new);
        projection.setUserIdString(request.userIdString());
        projection.setEmail(request.email().trim());
        projection.setAlias(request.alias().trim());
        return userRepository.save(projection);
    }

    private void publicarEventoSolicitud(String eventType, SolicitudEntidad request, String status) {
        ProyeccionUsuarioEntidad user = userRepository.findById(request.getUserIdString())
                .orElseThrow(() -> new ExcepcionApi(HttpStatus.INTERNAL_SERVER_ERROR, "La proyección del usuario está incompleta."));
        publicadorKafka.publicar(
                "solicitudes.eventos",
                request.getRequestId(),
                new EventoSolicitud(
                        UUID.randomUUID().toString(),
                        eventType,
                        request.getRequestId(),
                        request.getFolio(),
                        request.getUserIdString(),
                        user.getEmail(),
                        user.getAlias(),
                        status,
                        request.getEstimatedPrice().toPlainString()
                )
        );
    }

    private SolicitudEntidad findRequest(String id) {
        return requestRepository.findById(id)
                .orElseThrow(() -> new ExcepcionApi(HttpStatus.NOT_FOUND, "Solicitud no encontrada."));
    }

    private SeguimientoSolicitudEntidad findProgress(String id) {
        return progressRepository.findById(id)
                .orElseThrow(() -> new ExcepcionApi(HttpStatus.INTERNAL_SERVER_ERROR, "El seguimiento de la solicitud está incompleto."));
    }

    private RespuestaSolicitud toResponse(SolicitudEntidad request) {
        EspecificacionesSolicitudEntidad specs = specsRepository.findById(request.getRequestId())
                .orElseThrow(() -> new ExcepcionApi(HttpStatus.INTERNAL_SERVER_ERROR, "Las especificaciones de la solicitud están incompletas."));
        SeguimientoSolicitudEntidad progress = findProgress(request.getRequestId());
        return new RespuestaSolicitud(
                request.getRequestId(), request.getFolio(), request.getUserIdString(), request.getUserAlias(),
                specs.getEventType(), specs.getDimensions(), specs.getMaterialPreference(), specs.getColorPalette(),
                progress.getRequiredDate(), progress.getComments(), progress.getStatus(), progress.getCreatedAt(),
                request.getEstimatedPrice()
        );
    }
}
