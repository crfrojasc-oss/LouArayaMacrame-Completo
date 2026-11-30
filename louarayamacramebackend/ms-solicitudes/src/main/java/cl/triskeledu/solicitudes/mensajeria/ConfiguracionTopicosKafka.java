package cl.triskeledu.solicitudes.mensajeria;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class ConfiguracionTopicosKafka {
    @Bean
    public NewTopic topicoEventosSolicitudes() {
        return TopicBuilder.name("solicitudes.eventos")
                .partitions(1)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic topicoEventosUsuariosFallidos() {
        return TopicBuilder.name("usuarios.eventos.DLT")
                .partitions(1)
                .replicas(1)
                .build();
    }
}
