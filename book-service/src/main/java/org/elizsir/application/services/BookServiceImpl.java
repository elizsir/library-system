package org.elizsir.application.services;

import lombok.RequiredArgsConstructor;
import org.elizsir.application.contracts.BookService;
import org.elizsir.application.dto.request.BookRequestDto;
import org.elizsir.application.dto.response.BookResponseDto;
import org.elizsir.application.exceptions.BookNotFoundException;
import org.elizsir.application.mappers.BookMapper;
import org.elizsir.domain.entities.Reservation;
import org.elizsir.domain.repositories.BookRepository;
import org.elizsir.domain.repositories.ReservationRepository;
import org.elizsir.enums.Action;
import org.elizsir.events.BookEvent;
import org.elizsir.infrastructure.rabbit.EventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class BookServiceImpl implements BookService {
    private final BookRepository bookRepository;
    private final BookMapper bookMapper;
    private final EventPublisher eventPublisher;
    private final ReservationRepository reservationRepository;

    @Transactional
    @Override
    public BookResponseDto create(BookRequestDto bookRequestDto) {
        var book = bookRepository.save(bookMapper.toModel(bookRequestDto));

        eventPublisher.publishBookEvent(new BookEvent(book.getId(), book.getName(), Action.CREATE));

        return bookMapper.toDto(book);
    }

    @Transactional
    @Override
    public void deleteById(UUID id) {
        var bookOptional = bookRepository.findById(id);
        if (bookOptional.isEmpty()){
            throw new BookNotFoundException("Book with id : " + id + "is not found");
        }

        var book = bookOptional.get();
        book.deleteBook();

        var reservations = reservationRepository.findByBookId(id);
        reservations.forEach(r -> {r.deleteReservation(); reservationRepository.save(r);});

        eventPublisher.publishBookEvent(new BookEvent(book.getId(), book.getName(), Action.DELETE));

        bookRepository.save(book);
    }

    @Override
    public BookResponseDto findById(UUID id) {
        var bookOptional = bookRepository.findById(id);
        if (bookOptional.isEmpty()){
            throw new BookNotFoundException("Book with id : " + id + "is not found");
        }

        var book = bookOptional.get();
        var reservations = reservationRepository.findByBookId(id);

        return bookMapper.toDtoWithReservations(book, reservations);
    }

    @Override
    public List<BookResponseDto> findAll() {
        var books = bookRepository.findAll();
        return books.stream().map(book -> {
            var reservations = reservationRepository.findByBookId(book.getId());
            return bookMapper.toDtoWithReservations(book, reservations);
        }).toList();
    }

    @Override
    public BookResponseDto addReservation(Reservation reservation) {
        var bookOptional = bookRepository.findById(reservation.getBookId());
        if (bookOptional.isEmpty()){
            throw new BookNotFoundException("Book with id : " + reservation.getBookId() + "is not found");
        }

        var book = bookOptional.get();
        book.addReservation(reservation);
        return bookMapper.toDto(book);
    }
}
