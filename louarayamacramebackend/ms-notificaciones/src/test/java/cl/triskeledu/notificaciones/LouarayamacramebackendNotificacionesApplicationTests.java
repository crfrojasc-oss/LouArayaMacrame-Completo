package cl.triskeledu.notificaciones;

import static org.junit.jupiter.api.Assertions.assertEquals;

import cl.triskeledu.contratos.EventoCampanna;
import cl.triskeledu.contratos.EventoSolicitud;
import cl.triskeledu.contratos.EventoUsuario;
import cl.triskeledu.contratos.UsuarioProyeccionEvento;
import java.util.List;
import org.apache.kafka.common.header.internals.RecordHeaders;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.kafka.support.serializer.JsonSerializer;

@SpringBootTest
@ActiveProfiles("test")
class LouarayamacramebackendNotificacionesApplicationTests {

	@Test
	void contextLoads() {
	}

	@Test
	void serializaYDeserializaContratosCompartidos() {
		verificarVueltaCompleta(new EventoUsuario(
				"evento-usuario-1", "USUARIO_CREADO", "user-1", "cliente@ejemplo.cl", "cliente", "CLIENTE"
		));
		verificarVueltaCompleta(new EventoSolicitud(
				"evento-solicitud-1", "SOLICITUD_CREADA", "req-1", "COT-2026-ABC123",
				"user-1", "cliente@ejemplo.cl", "cliente", "Pendiente", "0.00"
		));
		verificarVueltaCompleta(new EventoCampanna(
				"evento-campanna-1", "CAMPANNA_PUBLICADA", "camp-1",
				"Campaña", "Nueva colección", List.of(
						new UsuarioProyeccionEvento("user-1", "cliente1@ejemplo.cl", "cliente1"),
						new UsuarioProyeccionEvento("user-2", "cliente2@ejemplo.cl", "cliente2")
				)
		));
	}

	private void verificarVueltaCompleta(Object evento) {
		String topic = "prueba.eventos";
		RecordHeaders headers = new RecordHeaders();
		JsonSerializer<Object> serializer = new JsonSerializer<>();
		JsonDeserializer<Object> deserializer = new JsonDeserializer<>(Object.class);
		deserializer.addTrustedPackages("cl.triskeledu.contratos");

		Object recuperado = deserializer.deserialize(topic, headers, serializer.serialize(topic, headers, evento));

		assertEquals(evento, recuperado);
	}

}
