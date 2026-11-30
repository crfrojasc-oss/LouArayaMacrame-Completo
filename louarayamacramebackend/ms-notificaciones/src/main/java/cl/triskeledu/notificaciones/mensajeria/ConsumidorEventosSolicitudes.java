package cl.triskeledu.notificaciones.mensajeria;

import cl.triskeledu.contratos.EventoSolicitud;
import cl.triskeledu.notificaciones.dto.SolicitudCreacionNotificacion;
import cl.triskeledu.notificaciones.dto.SolicitudProyeccionUsuario;
import cl.triskeledu.notificaciones.service.ServicioNotificaciones;
import java.util.List;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class ConsumidorEventosSolicitudes {
    private final ServicioNotificaciones servicioNotificaciones;

    public ConsumidorEventosSolicitudes(ServicioNotificaciones servicioNotificaciones) {
        this.servicioNotificaciones = servicioNotificaciones;
    }

    @KafkaListener(topics = "solicitudes.eventos")
    public void crearNotificacion(EventoSolicitud evento) {
        String title;
        String message;
        switch (evento.eventType()) {
            case "SOLICITUD_CREADA" -> {
                title = "Solicitud recibida";
                message = "Recibimos tu solicitud " + evento.folio() + " y está pendiente de revisión.";
            }
            case "ESTADO_ACTUALIZADO" -> {
                title = "Actualización de solicitud";
                message = "Tu solicitud " + evento.folio() + " ahora está en estado: " + evento.status() + ".";
            }
            case "PRESUPUESTO_ACTUALIZADO" -> {
                title = "Presupuesto actualizado";
                message = "El presupuesto de tu solicitud " + evento.folio() + " es " + evento.estimatedPrice() + ".";
            }
            default -> throw new IllegalArgumentException("Tipo de evento de solicitud desconocido: " + evento.eventType());
        }
        servicioNotificaciones.createFromEvent(
                evento.eventId(),
                new SolicitudCreacionNotificacion(
                        title,
                        message,
                        "Solicitud",
                        "request_history",
                        List.of(evento.userIdString())
                ),
                List.of(new SolicitudProyeccionUsuario(
                        evento.userIdString(),
                        evento.email(),
                        evento.alias()
                ))
        );
    }
}
