package cl.triskeledu.solicitudes.config;

import cl.triskeledu.seguridad.jwt.FiltroAutenticacionJwt;
import cl.triskeledu.seguridad.jwt.ManejadorErroresJwt;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class ConfiguracionSeguridad {
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            FiltroAutenticacionJwt filtroJwt,
            ManejadorErroresJwt manejadorErroresJwt
    ) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint(manejadorErroresJwt)
                        .accessDeniedHandler(manejadorErroresJwt))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/v3/api-docs", "/v3/api-docs/**", "/swagger-ui.html", "/swagger-ui/**", "/webjars/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/solicitudes/proyecciones/usuarios").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/solicitudes/*/estado", "/api/solicitudes/*/presupuesto").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/solicitudes/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/solicitudes/**").hasAnyRole("CLIENTE", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/solicitudes/**").hasAnyRole("CLIENTE", "ADMIN")
                        .anyRequest().authenticated())
                .addFilterBefore(filtroJwt, UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}
