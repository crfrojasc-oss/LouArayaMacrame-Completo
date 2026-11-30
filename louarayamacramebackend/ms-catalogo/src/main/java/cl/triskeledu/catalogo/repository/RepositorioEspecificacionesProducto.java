package cl.triskeledu.catalogo.repository;

import cl.triskeledu.catalogo.model.EspecificacionesProductoEntidad;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositorioEspecificacionesProducto extends JpaRepository<EspecificacionesProductoEntidad, String> {
}
