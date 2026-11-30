package cl.triskeledu.campannas.repository;

import cl.triskeledu.campannas.model.ColeccionEntidad;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositorioColecciones extends JpaRepository<ColeccionEntidad, String> {
}
