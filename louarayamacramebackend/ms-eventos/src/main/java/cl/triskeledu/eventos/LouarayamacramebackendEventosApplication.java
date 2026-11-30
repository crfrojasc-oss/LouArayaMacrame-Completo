package cl.triskeledu.eventos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;
import cl.triskeledu.seguridad.jwt.ConfiguracionJwt;
import cl.triskeledu.seguridad.jwt.ConfiguracionOpenApi;

@SpringBootApplication
@Import({ConfiguracionJwt.class, ConfiguracionOpenApi.class})
public class LouarayamacramebackendEventosApplication {

	public static void main(String[] args) {
		SpringApplication.run(LouarayamacramebackendEventosApplication.class, args);
	}

}
