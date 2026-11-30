package cl.triskeledu.solicitudes.mensajeria;

import cl.triskeledu.contratos.EventoUsuario;
import cl.triskeledu.solicitudes.dto.SolicitudProyeccionUsuario;
import cl.triskeledu.solicitudes.service.ServicioSolicitudes;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class ConsumidorEventosUsuarios {
    private final ServicioSolicitudes servicioSolicitudes;

    public ConsumidorEventosUsuarios(ServicioSolicitudes servicioSolicitudes) {
        this.servicioSolicitudes = servicioSolicitudes;
    }

    @KafkaListener(topics = "usuarios.eventos")
    public void sincronizarProyeccion(EventoUsuario evento) {
        servicioSolicitudes.syncUserProjection(new SolicitudProyeccionUsuario(
                evento.userIdString(),
                evento.email(),
                evento.alias()
        ));
    }
}
