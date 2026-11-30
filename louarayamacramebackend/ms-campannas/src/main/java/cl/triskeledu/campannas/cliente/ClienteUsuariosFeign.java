package cl.triskeledu.campannas.cliente;

import java.util.List;
import cl.triskeledu.campannas.dto.RespuestaProyeccionUsuarioRemota;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "ms-usuarios", path = "/api/usuarios")
public interface ClienteUsuariosFeign {
    @GetMapping("/ids")
    List<String> buscarIdsPorRol(@RequestParam("role") String role);

    @GetMapping("/proyecciones")
    List<RespuestaProyeccionUsuarioRemota> buscarProyeccionesPorRol(@RequestParam("role") String role);
}
