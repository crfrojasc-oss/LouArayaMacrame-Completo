package cl.triskeledu.solicitudes.repository;

import cl.triskeledu.solicitudes.model.SeguimientoSolicitudEntidad;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositorioSeguimientoSolicitudes extends JpaRepository<SeguimientoSolicitudEntidad, String> {
}
