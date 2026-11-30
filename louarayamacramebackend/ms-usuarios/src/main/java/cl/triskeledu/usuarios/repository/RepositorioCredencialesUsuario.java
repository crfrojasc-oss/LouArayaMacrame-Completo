package cl.triskeledu.usuarios.repository;

import cl.triskeledu.usuarios.model.CredencialesUsuarioEntidad;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositorioCredencialesUsuario extends JpaRepository<CredencialesUsuarioEntidad, Long> {
    List<CredencialesUsuarioEntidad> findAllByRoleIgnoreCase(String role);
}
