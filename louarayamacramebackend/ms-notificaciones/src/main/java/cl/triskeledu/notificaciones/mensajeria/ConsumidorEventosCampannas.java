package cl.triskeledu.notificaciones.mensajeria;

import cl.triskeledu.contratos.EventoCampanna;
import cl.triskeledu.notificaciones.dto.SolicitudCreacionNotificacion;
import cl.triskeledu.notificaciones.dto.SolicitudProyeccionUsuario;
import java.util.List;
import cl.triskeledu.notificaciones.service.ServicioNotificaciones;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class ConsumidorEventosCampannas {
    private final ServicioNotificaciones servicioNotificaciones;

    public ConsumidorEventosCampannas(ServicioNotificaciones servicioNotificaciones) {
        this.servicioNotificaciones = servicioNotificaciones;
    }

    @KafkaListener(topics = "campannas.eventos")
    public void crearNotificacion(EventoCampanna evento) {
        List<SolicitudProyeccionUsuario> userProjections = evento.users().stream()
                .map(user -> new SolicitudProyeccionUsuario(user.userIdString(), user.email(), user.alias()))
                .toList();
        servicioNotificaciones.createFromEvent(
                evento.eventId(),
                new SolicitudCreacionNotificacion(
                        "Nueva campaña disponible",
                        evento.title() + ": " + evento.subtitle(),
                        "Campaña",
                        "catalog",
                        userProjections.stream().map(SolicitudProyeccionUsuario::userIdString).toList()
                ),
                userProjections
        );
    }
}
