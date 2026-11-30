package cl.triskeledu.notificaciones.repository;

import cl.triskeledu.notificaciones.model.ProyeccionUsuarioEntidad;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositorioProyeccionesUsuarios extends JpaRepository<ProyeccionUsuarioEntidad, String> {
}
