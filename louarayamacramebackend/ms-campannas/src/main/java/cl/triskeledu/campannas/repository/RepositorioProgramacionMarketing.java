package cl.triskeledu.campannas.repository;

import cl.triskeledu.campannas.model.ProgramacionMarketingEntidad;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositorioProgramacionMarketing extends JpaRepository<ProgramacionMarketingEntidad, String> {
    List<ProgramacionMarketingEntidad> findAllByActiveTrue();
}
