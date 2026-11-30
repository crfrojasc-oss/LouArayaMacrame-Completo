package cl.triskeledu.campannas.repository;

import cl.triskeledu.campannas.model.ContenidoMarketingEntidad;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositorioContenidoMarketing extends JpaRepository<ContenidoMarketingEntidad, String> {
    List<ContenidoMarketingEntidad> findAllByContentTypeOrderByTitleAsc(String contentType);
}
