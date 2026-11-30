package cl.triskeledu.eventos.repository;

import cl.triskeledu.eventos.model.InformacionEventoEntidad;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositorioInformacionEventos extends JpaRepository<InformacionEventoEntidad, String> {
}
