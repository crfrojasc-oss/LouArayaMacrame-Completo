package cl.triskeledu.usuarios.repository;

import cl.triskeledu.usuarios.model.PerfilUsuarioEntidad;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositorioPerfilesUsuarios extends JpaRepository<PerfilUsuarioEntidad, Long> {
}
