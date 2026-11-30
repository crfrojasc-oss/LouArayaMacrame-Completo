package cl.triskeledu.solicitudes.mensajeria;

import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class PublicadorKafka {
    private static final Logger LOGGER = LoggerFactory.getLogger(PublicadorKafka.class);
    private final KafkaTemplate<Object, Object> kafkaTemplate;

    public PublicadorKafka(KafkaTemplate<Object, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publicar(String topic, String key, Object evento) {
        try {
            kafkaTemplate.send(topic, key, evento).get(1, TimeUnit.SECONDS);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            LOGGER.warn("Publicación Kafka interrumpida en el tópico {}.", topic, exception);
        } catch (Exception exception) {
            LOGGER.warn("Kafka no está disponible. Omitiendo envío de evento al tópico {}.", topic);
        }
    }
}
