package cl.triskeledu.solicitudes.repository;

import cl.triskeledu.solicitudes.model.SolicitudEntidad;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositorioSolicitudes extends JpaRepository<SolicitudEntidad, String> {
    List<SolicitudEntidad> findAllByOrderByFolioDesc();
    List<SolicitudEntidad> findAllByUserIdStringOrderByFolioDesc(String userIdString);
}
