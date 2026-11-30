package cl.triskeledu.puertaenlace;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = "eureka.client.enabled=false")
class PruebaPuertaEnlaceTest {
    @LocalServerPort
    private int port;

    @Autowired
    private RouteLocator routeLocator;

    private WebTestClient webTestClient;

    @BeforeEach
    void crearClienteHttp() {
        webTestClient = WebTestClient.bindToServer()
                .baseUrl("http://localhost:" + port)
                .build();
    }

    @Test
    void configuraRutasParaLosSeisMicroserviciosYDocumentacion() {
        Set<String> routeIds = routeLocator.getRoutes()
                .map(route -> route.getId())
                .collectList()
                .block()
                .stream()
                .collect(java.util.stream.Collectors.toSet());

        assertThat(routeIds).contains(
                "usuarios", "catalogo", "imagenes-productos", "eventos", "solicitudes", "notificaciones", "campannas",
                "colecciones", "docs-usuarios", "docs-catalogo", "docs-eventos",
                "docs-solicitudes", "docs-notificaciones", "docs-campannas"
        );
    }

    @Test
    void publicaLaConfiguracionDeSwaggerConLosSeisServicios() {
        webTestClient.get()
                .uri("/v3/api-docs/swagger-config")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.urls.length()").isEqualTo(6)
                .jsonPath("$.urls[?(@.url == '/docs/usuarios')]").exists()
                .jsonPath("$.urls[?(@.url == '/docs/campannas')]").exists();
    }
}
