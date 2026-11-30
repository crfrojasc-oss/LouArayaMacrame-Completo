package cl.triskeledu.catalogo.repository;

import cl.triskeledu.catalogo.model.ProductoEntidad;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositorioProductos extends JpaRepository<ProductoEntidad, String> {
    List<ProductoEntidad> findAllByOrderByNameAsc();
    Optional<ProductoEntidad> findByNameIgnoreCase(String name);
}
