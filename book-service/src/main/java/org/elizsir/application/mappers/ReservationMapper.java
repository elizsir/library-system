package org.elizsir.application.mappers;

import org.elizsir.application.dto.request.ReservationRequestDto;
import org.elizsir.application.dto.response.ReservationResponseDto;
import org.elizsir.domain.entities.Reservation;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class ReservationMapper {
    public Reservation toModel(ReservationRequestDto reservationRequestDto, UUID userId){
        return new Reservation(userId, reservationRequestDto.bookId(),
                reservationRequestDto.startTime(), reservationRequestDto.finishTime());
    }

    public ReservationResponseDto toDto(Reservation reservation){
        return new ReservationResponseDto(reservation.getId(), reservation.getUserId(), reservation.getBookId(),
                reservation.getStartTime(), reservation.getFinishTime(), reservation.getCreatedAt(), reservation.isDeleted());
    }
}
