package cl.triskeledu.solicitudes.repository;

import cl.triskeledu.solicitudes.model.ProyeccionUsuarioEntidad;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositorioProyeccionesUsuarios extends JpaRepository<ProyeccionUsuarioEntidad, String> {
}
