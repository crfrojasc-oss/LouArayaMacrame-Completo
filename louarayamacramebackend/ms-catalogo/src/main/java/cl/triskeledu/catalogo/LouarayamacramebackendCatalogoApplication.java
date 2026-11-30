package cl.triskeledu.catalogo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;
import cl.triskeledu.seguridad.jwt.ConfiguracionJwt;
import cl.triskeledu.seguridad.jwt.ConfiguracionOpenApi;

@SpringBootApplication
@Import({ConfiguracionJwt.class, ConfiguracionOpenApi.class})
public class LouarayamacramebackendCatalogoApplication {

	public static void main(String[] args) {
		SpringApplication.run(LouarayamacramebackendCatalogoApplication.class, args);
	}

}
