package org.elizsir.infrastructure.rabbit;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.elizsir.events.BookEvent;
import org.elizsir.events.ReservationEvent;
import org.elizsir.events.UserEvent;
import org.elizsir.infrastructure.exceptions.RabbitException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import static org.elizsir.infrastructure.rabbit.RabbitMQConfig.EXCHANGE;
import static org.elizsir.infrastructure.rabbit.RabbitMQConfig.ROUTING_KEY;

@Slf4j
@Component
@RequiredArgsConstructor
public class EventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publishBookEvent(BookEvent event) {
        try {
            rabbitTemplate.convertAndSend(EXCHANGE, ROUTING_KEY, event);
        } catch (Exception e) {
            throw new RabbitException("Failed to publish book event");
        }
    }

    public void publishReservationEvent(ReservationEvent event) {
        try {
            rabbitTemplate.convertAndSend(EXCHANGE, ROUTING_KEY, event);
        } catch (Exception e) {
            throw new RabbitException("Failed to publish reservation event");
        }
    }

    public void publishUserEvent(UserEvent event) {
        try {
            rabbitTemplate.convertAndSend(EXCHANGE, ROUTING_KEY, event);
        } catch (Exception e) {
            throw new RabbitException("Failed to publish user event");
        }
    }
}