package cl.triskeledu.solicitudes.cliente;

import cl.triskeledu.solicitudes.dto.RespuestaUsuarioRemota;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "ms-usuarios", path = "/api/usuarios")
public interface ClienteUsuariosFeign {
    @GetMapping("/{userIdString}")
    RespuestaUsuarioRemota buscarPorId(@PathVariable("userIdString") String userIdString);
}
