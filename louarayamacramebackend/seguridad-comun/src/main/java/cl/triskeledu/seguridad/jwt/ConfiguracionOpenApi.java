package cl.triskeledu.seguridad.jwt;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class ConfiguracionOpenApi {
    @Bean
    public OpenAPI openApi(@Value("${spring.application.name:LouArayaMacrame}") String serviceName) {
        return new OpenAPI()
                .info(new Info()
                        .title("API " + serviceName)
                        .version("1.0.0")
                        .description("Documentación REST del microservicio " + serviceName + "."))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
