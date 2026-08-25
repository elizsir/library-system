package org.elizsir.application.contracts;

import org.elizsir.application.dto.request.BookRequestDto;
import org.elizsir.application.dto.response.BookResponseDto;
import org.elizsir.domain.entities.Reservation;

import java.util.List;
import java.util.UUID;

public interface BookService {
    BookResponseDto create(BookRequestDto bookRequestDto);
    void deleteById(UUID id);
    BookResponseDto findById(UUID id);
    List<BookResponseDto> findAll();
    BookResponseDto addReservation(Reservation reservation);
}
