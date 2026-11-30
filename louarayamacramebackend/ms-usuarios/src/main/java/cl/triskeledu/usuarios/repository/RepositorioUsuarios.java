package cl.triskeledu.usuarios.repository;

import cl.triskeledu.usuarios.model.UsuarioEntidad;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositorioUsuarios extends JpaRepository<UsuarioEntidad, Long> {
    Optional<UsuarioEntidad> findByUserIdString(String userIdString);
    Optional<UsuarioEntidad> findByEmailIgnoreCaseOrAliasIgnoreCase(String email, String alias);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByAliasIgnoreCase(String alias);
}
