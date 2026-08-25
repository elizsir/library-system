package org.elizsir.application.mappers;

import org.elizsir.application.dto.request.BookRequestDto;
import org.elizsir.application.dto.response.BookResponseDto;
import org.elizsir.application.dto.response.ReservationResponseDto;
import org.elizsir.domain.entities.Book;
import org.elizsir.domain.entities.Reservation;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class BookMapper {

    public Book toModel(BookRequestDto bookRequestDto){
        return new Book(bookRequestDto.name(), bookRequestDto.author());
    }

    public BookResponseDto toDto(Book book){
        var reservations = book.getReservations().stream().map(r -> new ReservationResponseDto(r.getId(), r.getUserId(), r.getBookId(),
                r.getStartTime(), r.getFinishTime(), r.getCreatedAt(), r.isDeleted())).toList();
        return new BookResponseDto(book.getName(), book.getAuthor(), book.getId(), reservations,
                book.getCreatedAt(), book.isDeleted());
    }

    public BookResponseDto toDtoWithReservations(Book book, List<Reservation> reservations) {
        return new BookResponseDto(book.getName(), book.getAuthor(), book.getId(), reservations.stream().map(r -> new ReservationResponseDto(r.getId(), r.getUserId(), r.getBookId(),
                r.getStartTime(), r.getFinishTime(), r.getCreatedAt(), r.isDeleted())).toList(),
                book.getCreatedAt(), book.isDeleted());
    }
}
