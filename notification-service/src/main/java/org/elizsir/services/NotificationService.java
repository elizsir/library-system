package org.elizsir.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.elizsir.events.BookEvent;
import org.elizsir.events.ReservationEvent;
import org.elizsir.events.UserEvent;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    public void sendBookNotification(BookEvent event) {
        log.info("BOOK EVENT: id={}, name='{}', action={}",
                event.id(),
                event.name(),
                event.action()
        );
    }

    public void sendReservationNotification(ReservationEvent event) {
        log.info("RESERVATION EVENT: reservationId={}, bookId={}, userId={}, action={}",
                event.id(),
                event.bookId(),
                event.userId(),
                event.action()
        );
    }

    public void sendUserNotification(UserEvent event) {
        log.info("USER EVENT: id={}, name='{}', role={}, action={}",
                event.id(),
                event.name(),
                event.role(),
                event.action()
        );
    }
}