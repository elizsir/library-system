package org.elizsir.application.contracts;

import org.elizsir.application.dto.request.ReservationRequestDto;
import org.elizsir.application.dto.response.ReservationResponseDto;

import java.util.List;
import java.util.UUID;

public interface ReservationService {
    ReservationResponseDto create(ReservationRequestDto reservationRequestDto, UUID userId);
    void deleteById(UUID id);
    ReservationResponseDto findById(UUID id);
    List<ReservationResponseDto> findByUserId(UUID userId);
    List<ReservationResponseDto> findByBookId(UUID bookId);
    List<ReservationResponseDto> findAll();

    boolean isOwner(UUID reservationId, UUID userId);
}
