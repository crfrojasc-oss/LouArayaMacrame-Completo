package cl.triskeledu.solicitudes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;
import cl.triskeledu.seguridad.jwt.ConfiguracionJwt;
import cl.triskeledu.seguridad.jwt.ConfiguracionOpenApi;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.kafka.annotation.EnableKafka;

@SpringBootApplication
@Import({ConfiguracionJwt.class, ConfiguracionOpenApi.class})
@EnableFeignClients
@EnableKafka
public class LouarayamacramebackendSolicitudesApplication {

	public static void main(String[] args) {
		SpringApplication.run(LouarayamacramebackendSolicitudesApplication.class, args);
	}

}
