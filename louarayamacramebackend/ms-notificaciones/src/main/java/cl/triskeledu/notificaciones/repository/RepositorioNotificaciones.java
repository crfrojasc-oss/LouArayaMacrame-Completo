package cl.triskeledu.notificaciones.repository;

import cl.triskeledu.notificaciones.model.NotificacionEntidad;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositorioNotificaciones extends JpaRepository<NotificacionEntidad, String> {
}
