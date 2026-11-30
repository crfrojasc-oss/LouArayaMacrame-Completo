package cl.triskeledu.eventos.repository;

import cl.triskeledu.eventos.model.EventoEntidad;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositorioEventos extends JpaRepository<EventoEntidad, String> {
}
