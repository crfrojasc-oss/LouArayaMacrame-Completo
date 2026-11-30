package cl.triskeledu.notificaciones.repository;

import cl.triskeledu.notificaciones.model.EntregaNotificacionEntidad;
import cl.triskeledu.notificaciones.model.IdentificadorEntregaNotificacion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositorioEntregasNotificaciones extends JpaRepository<EntregaNotificacionEntidad, IdentificadorEntregaNotificacion> {
    List<EntregaNotificacionEntidad> findAllByIdUserIdStringOrderByDateLabelDesc(String userIdString);
    List<EntregaNotificacionEntidad> findAllByIdUserIdStringAndReadFalse(String userIdString);
}
