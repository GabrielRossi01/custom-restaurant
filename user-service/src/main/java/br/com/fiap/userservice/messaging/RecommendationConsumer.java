package br.com.fiap.userservice.messaging;

import br.com.fiap.userservice.config.RabbitMQConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@Slf4j
public class RecommendationConsumer {

    @RabbitListener(queues = RabbitMQConfig.QUEUE)
    public void consume(RecommendationEvent event) {
        log.info("Evento recebido via RabbitMQ");
        log.info("Usuário  : {} (id: {})", event.userName(), event.userId());
        log.info("Sugestões: {}", event.restaurantNames());
        log.info("Gerado em: {}", event.occurredAt());
    }

    public record RecommendationEvent(
        Long userId,
        String userName,
        List<String> restaurantNames,
        LocalDateTime occurredAt
    ) {}
}