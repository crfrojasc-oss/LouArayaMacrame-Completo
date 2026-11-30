package cl.triskeledu.notificaciones.mensajeria;

import cl.triskeledu.contratos.EventoUsuario;
import cl.triskeledu.notificaciones.dto.SolicitudProyeccionUsuario;
import cl.triskeledu.notificaciones.service.ServicioNotificaciones;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class ConsumidorEventosUsuarios {
    private final ServicioNotificaciones servicioNotificaciones;

    public ConsumidorEventosUsuarios(ServicioNotificaciones servicioNotificaciones) {
        this.servicioNotificaciones = servicioNotificaciones;
    }

    @KafkaListener(topics = "usuarios.eventos")
    public void sincronizarProyeccion(EventoUsuario evento) {
        servicioNotificaciones.syncUserProjection(new SolicitudProyeccionUsuario(
                evento.userIdString(),
                evento.email(),
                evento.alias()
        ));
    }
}
