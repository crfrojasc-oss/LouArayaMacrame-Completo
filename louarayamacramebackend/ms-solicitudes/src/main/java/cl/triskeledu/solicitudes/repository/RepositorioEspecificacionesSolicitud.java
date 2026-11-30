package cl.triskeledu.solicitudes.repository;

import cl.triskeledu.solicitudes.model.EspecificacionesSolicitudEntidad;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositorioEspecificacionesSolicitud extends JpaRepository<EspecificacionesSolicitudEntidad, String> {
}
