package cl.triskeledu.catalogo.controller;

import cl.triskeledu.catalogo.dto.SolicitudProducto;
import cl.triskeledu.catalogo.dto.RespuestaProducto;
import cl.triskeledu.catalogo.service.ServicioProductos;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/productos")
public class ControladorProductos {
    private final ServicioProductos productService;

    public ControladorProductos(ServicioProductos productService) {
        this.productService = productService;
    }

    @GetMapping
    public List<RespuestaProducto> findAll(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Boolean available
    ) {
        return productService.findAll(category, q, available);
    }

    @GetMapping("/{productId}")
    public RespuestaProducto findById(@PathVariable String productId) {
        return productService.findById(productId);
    }

    @GetMapping("/qr/{code}")
    public RespuestaProducto findByQr(@PathVariable String code) {
        return productService.findByQr(code);
    }

    @PostMapping
    @SecurityRequirement(name = "bearerAuth")
    @ResponseStatus(HttpStatus.CREATED)
    public RespuestaProducto create(@Valid @RequestBody SolicitudProducto request) {
        return productService.create(request);
    }

    @PutMapping("/{productId}")
    @SecurityRequirement(name = "bearerAuth")
    public RespuestaProducto update(@PathVariable String productId, @Valid @RequestBody SolicitudProducto request) {
        return productService.update(productId, request);
    }

    @PatchMapping("/{productId}/favorito")
    @SecurityRequirement(name = "bearerAuth")
    public RespuestaProducto toggleFavorite(@PathVariable String productId) {
        return productService.toggleFavorite(productId);
    }

    @DeleteMapping("/{productId}")
    @SecurityRequirement(name = "bearerAuth")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String productId) {
        productService.delete(productId);
    }
}
