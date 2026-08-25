package org.elizsir.rabbit;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.elizsir.events.BookEvent;
import org.elizsir.events.ReservationEvent;
import org.elizsir.events.UserEvent;
import org.elizsir.services.NotificationService;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class EventConsumer {

    private final NotificationService notificationService;

    @RabbitListener(
            queuesToDeclare = @Queue(name = "notification.queue", durable = "true"),
            containerFactory = "rabbitListenerContainerFactory"
    )
    public void handleUserEvent(UserEvent event) {
        notificationService.sendUserNotification(event);
    }

    @RabbitListener(
            queuesToDeclare = @Queue(name = "notification.queue", durable = "true"),
            containerFactory = "rabbitListenerContainerFactory"
    )
    public void handleBookEvent(BookEvent event) {
        notificationService.sendBookNotification(event);
    }

    @RabbitListener(
            queuesToDeclare = @Queue(name = "notification.queue", durable = "true"),
            containerFactory = "rabbitListenerContainerFactory"
    )
    public void handleReservationEvent(ReservationEvent event) {
        notificationService.sendReservationNotification(event);
    }
}