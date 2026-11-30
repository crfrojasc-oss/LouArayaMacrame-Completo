package cl.triskeledu.seguridad.jwt;

import org.springframework.beans.factory.annotation.Value;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

@Configuration(proxyBeanMethods = false)
public class ConfiguracionJwt {
    @Bean
    public ServicioTokenJwt servicioTokenJwt(
            @Value("${jwt.secret:}") String secret,
            @Value("${jwt.expiration-ms:3600000}") long expirationMillis
    ) {
        return new ServicioTokenJwt(secret, expirationMillis);
    }

    @Bean
    public FiltroAutenticacionJwt filtroAutenticacionJwt(ServicioTokenJwt servicioTokenJwt) {
        return new FiltroAutenticacionJwt(servicioTokenJwt);
    }

    @Bean
    public ManejadorErroresJwt manejadorErroresJwt() {
        return new ManejadorErroresJwt();
    }

    @Bean
    public RequestInterceptor bearerTokenInterceptor() {
        return template -> {
            if (template.headers().containsKey("Authorization")) {
                return;
            }
            if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
                HttpServletRequest request = attributes.getRequest();
                String authorization = request.getHeader("Authorization");
                if (StringUtils.hasText(authorization)) {
                    template.header("Authorization", authorization);
                }
            }
        };
    }
}
