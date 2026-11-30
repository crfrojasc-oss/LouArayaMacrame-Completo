package cl.triskeledu.eventos.repository;

import cl.triskeledu.eventos.model.HorarioEventoEntidad;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositorioHorariosEvento extends JpaRepository<HorarioEventoEntidad, String> {
}
