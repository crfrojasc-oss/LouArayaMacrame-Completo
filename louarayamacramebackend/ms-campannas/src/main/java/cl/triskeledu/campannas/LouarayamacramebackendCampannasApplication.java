package cl.triskeledu.campannas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;
import cl.triskeledu.seguridad.jwt.ConfiguracionJwt;
import cl.triskeledu.seguridad.jwt.ConfiguracionOpenApi;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@Import({ConfiguracionJwt.class, ConfiguracionOpenApi.class})
@EnableFeignClients
public class LouarayamacramebackendCampannasApplication {

	public static void main(String[] args) {
		SpringApplication.run(LouarayamacramebackendCampannasApplication.class, args);
	}

}
