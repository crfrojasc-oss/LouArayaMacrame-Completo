package cl.triskeledu.catalogo;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;

@SpringBootTest
class LouarayamacramebackendCatalogoApplicationTests {

	@Test
	void contextLoads() {
	}

	@Test
	void incluyeLasImagenesDeProductosEnLosRecursosDelServicio() {
		for (String imageName : List.of(
				"arco_nupcial",
				"camino_mesa",
				"lampara_colgante",
				"porta_macetero",
				"tapiz_muro"
		)) {
			assertThat(new ClassPathResource("static/images/productos/" + imageName + ".jpg").exists())
					.as(imageName)
					.isTrue();
		}
	}

}
