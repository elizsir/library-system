package org.elizsir.infrastructure.postgres.mappers;

import org.elizsir.domain.entities.Reservation;
import org.elizsir.infrastructure.postgres.entities.ReservationJPA;
import org.springframework.stereotype.Component;

@Component
public class ReservationJPAMapper {
    public Reservation toModel(ReservationJPA reservationJPA){
        return new Reservation(reservationJPA.getId(), reservationJPA.getUserId(), reservationJPA.getBookId(),
                reservationJPA.getStartTime(), reservationJPA.getFinishTime(), reservationJPA.getCreatedAt(),
                reservationJPA.isDeleted());
    }

    public ReservationJPA toJPA(Reservation reservation){
        return new ReservationJPA(reservation.getId(), reservation.getUserId(), reservation.getBookId(),
                reservation.getStartTime(), reservation.getFinishTime(), reservation.getCreatedAt(), reservation.isDeleted());
    }
}
