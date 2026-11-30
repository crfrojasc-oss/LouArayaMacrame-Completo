package cl.triskeledu.catalogo.repository;

import cl.triskeledu.catalogo.model.RecursosProductoEntidad;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositorioRecursosProducto extends JpaRepository<RecursosProductoEntidad, String> {
    Optional<RecursosProductoEntidad> findByQrCodeIdIgnoreCase(String qrCodeId);
}
