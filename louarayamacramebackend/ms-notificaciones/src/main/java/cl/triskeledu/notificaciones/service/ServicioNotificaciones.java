package cl.triskeledu.notificaciones.service;

import cl.triskeledu.notificaciones.dto.SolicitudCreacionNotificacion;
import cl.triskeledu.notificaciones.dto.RespuestaNotificacion;
import cl.triskeledu.notificaciones.dto.SolicitudProyeccionUsuario;
import cl.triskeledu.notificaciones.dto.RespuestaUsuarioRemota;
import cl.triskeledu.notificaciones.exception.ExcepcionApi;
import cl.triskeledu.notificaciones.model.EntregaNotificacionEntidad;
import cl.triskeledu.notificaciones.model.IdentificadorEntregaNotificacion;
import cl.triskeledu.notificaciones.model.NotificacionEntidad;
import cl.triskeledu.notificaciones.model.ProyeccionUsuarioEntidad;
import cl.triskeledu.notificaciones.repository.RepositorioEntregasNotificaciones;
import cl.triskeledu.notificaciones.repository.RepositorioNotificaciones;
import cl.triskeledu.notificaciones.repository.RepositorioProyeccionesUsuarios;
import cl.triskeledu.notificaciones.cliente.ClienteUsuariosFeign;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ServicioNotificaciones {
    private static final Set<String> TYPES = Set.of("Campaña", "Solicitud", "Feria", "Novedad");
    private static final Set<String> ROUTES = Set.of("catalog", "map", "request_history", "dashboard");

    private final RepositorioProyeccionesUsuarios userRepository;
    private final RepositorioNotificaciones notificationRepository;
    private final RepositorioEntregasNotificaciones deliveryRepository;
    private final ClienteUsuariosFeign usersClient;

    public ServicioNotificaciones(
            RepositorioProyeccionesUsuarios userRepository,
            RepositorioNotificaciones notificationRepository,
            RepositorioEntregasNotificaciones deliveryRepository,
            ClienteUsuariosFeign usersClient
    ) {
        this.userRepository = userRepository;
        this.notificationRepository = notificationRepository;
        this.deliveryRepository = deliveryRepository;
        this.usersClient = usersClient;
    }

    @Transactional
    public List<RespuestaNotificacion> findForUser(String userIdString) {
        syncUserProjectionFromUsersService(userIdString);
        return deliveryRepository.findAllByIdUserIdStringOrderByDateLabelDesc(userIdString).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public RespuestaNotificacion create(SolicitudCreacionNotificacion request) {
        return create(request, "notif_" + UUID.randomUUID(), true);
    }

    @Transactional
    public RespuestaNotificacion createFromEvent(
            String eventId,
            SolicitudCreacionNotificacion request,
            List<SolicitudProyeccionUsuario> userProjections
    ) {
        if (userProjections == null || userProjections.isEmpty()) {
            throw new IllegalArgumentException("El evento debe incluir las proyecciones de sus destinatarios.");
        }
        userProjections.forEach(this::syncUserProjection);
        return create(request, "notif_" + eventId, false);
    }

    private RespuestaNotificacion create(
            SolicitudCreacionNotificacion request,
            String notificationId,
            boolean resolveUsersRemotely
    ) {
        if (!TYPES.contains(request.type())) {
            throw new ExcepcionApi(HttpStatus.BAD_REQUEST, "El tipo de notificación no es válido.");
        }
        if (!ROUTES.contains(request.targetRoute())) {
            throw new ExcepcionApi(HttpStatus.BAD_REQUEST, "La ruta destino no es válida.");
        }
        List<String> userIds = request.userIds().stream().distinct().toList();
        if (resolveUsersRemotely) {
            userIds.forEach(this::syncUserProjectionFromUsersService);
        } else {
            userIds.forEach(userId -> {
                if (!userRepository.existsById(userId)) {
                    throw new ExcepcionApi(HttpStatus.BAD_REQUEST, "El evento no incluye la proyección del usuario " + userId + ".");
                }
            });
        }
        NotificacionEntidad notification = new NotificacionEntidad();
        notification.setNotificationId(notificationId);
        notification.setTitle(request.title());
        notification.setMessage(request.message());
        notification.setNotificationType(request.type());
        notification.setTargetRoute(request.targetRoute());
        notification = notificationRepository.save(notification);

        RespuestaNotificacion firstResponse = null;
        for (String userId : userIds) {
            EntregaNotificacionEntidad delivery = new EntregaNotificacionEntidad();
            delivery.setId(new IdentificadorEntregaNotificacion(notification.getNotificationId(), userId));
            delivery.setDateLabel("Ahora");
            delivery.setRead(false);
            deliveryRepository.save(delivery);
            if (firstResponse == null) {
                firstResponse = toResponse(notification, delivery);
            }
        }
        return firstResponse;
    }

    @Transactional
    public RespuestaNotificacion markRead(String notificationId, String userIdString) {
        syncUserProjectionFromUsersService(userIdString);
        IdentificadorEntregaNotificacion id = new IdentificadorEntregaNotificacion(notificationId, userIdString);
        EntregaNotificacionEntidad delivery = deliveryRepository.findById(id)
                .orElseThrow(() -> new ExcepcionApi(HttpStatus.NOT_FOUND, "Notificación no encontrada para el usuario."));
        delivery.setRead(true);
        deliveryRepository.save(delivery);
        return toResponse(delivery);
    }

    @Transactional
    public int markAllRead(String userIdString) {
        syncUserProjectionFromUsersService(userIdString);
        List<EntregaNotificacionEntidad> unread = deliveryRepository.findAllByIdUserIdStringAndReadFalse(userIdString);
        unread.forEach(item -> item.setRead(true));
        deliveryRepository.saveAll(unread);
        return unread.size();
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

    private ProyeccionUsuarioEntidad syncUserProjectionFromUsersService(String userIdString) {
        RespuestaUsuarioRemota user = usersClient.buscarPorId(userIdString);
        return syncUserProjection(new SolicitudProyeccionUsuario(user.id(), user.email(), user.alias()));
    }

    private RespuestaNotificacion toResponse(EntregaNotificacionEntidad delivery) {
        NotificacionEntidad notification = notificationRepository.findById(delivery.getId().getNotificationId())
                .orElseThrow(() -> new ExcepcionApi(HttpStatus.INTERNAL_SERVER_ERROR, "El contenido de la notificación está incompleto."));
        return toResponse(notification, delivery);
    }

    private RespuestaNotificacion toResponse(NotificacionEntidad notification, EntregaNotificacionEntidad delivery) {
        return new RespuestaNotificacion(
                notification.getNotificationId(), delivery.getId().getUserIdString(),
                notification.getTitle(), notification.getMessage(), delivery.getDateLabel(),
                notification.getNotificationType(), delivery.isRead(), notification.getTargetRoute()
        );
    }
}
