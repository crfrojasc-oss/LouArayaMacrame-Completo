package cl.triskeledu.campannas.mensajeria;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class ConfiguracionTopicosKafka {
    @Bean
    public NewTopic topicoEventosCampannas() {
        return TopicBuilder.name("campannas.eventos")
                .partitions(1)
                .replicas(1)
                .build();
    }
}
