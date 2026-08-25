package org.elizsir.infrastructure.postgres.mappers;

import lombok.RequiredArgsConstructor;
import org.elizsir.domain.entities.Book;
import org.elizsir.infrastructure.postgres.entities.BookJPA;
import org.springframework.stereotype.Component;

import java.util.LinkedList;

@RequiredArgsConstructor
@Component
public class BookJPAMapper {
    private final ReservationJPAMapper reservationJPAMapper;

    public Book toModel(BookJPA bookJPA){
        return new Book(bookJPA.getName(), bookJPA.getAuthor(), bookJPA.getId(),
                new LinkedList<>(), bookJPA.getCreatedAt(), bookJPA.isDeleted());
    }

    public BookJPA toJPA(Book book){
        return new BookJPA(book.getName(), book.getAuthor(), book.getId(), book.getCreatedAt(), book.isDeleted());
    }
}
