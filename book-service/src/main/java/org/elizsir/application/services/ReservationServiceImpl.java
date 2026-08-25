package org.elizsir.application.services;

import lombok.RequiredArgsConstructor;
import org.elizsir.application.contracts.BookService;
import org.elizsir.application.contracts.ReservationService;
import org.elizsir.application.dto.request.ReservationRequestDto;
import org.elizsir.application.dto.response.ReservationResponseDto;
import org.elizsir.application.exceptions.ReservationNotFoundException;
import org.elizsir.application.mappers.ReservationMapper;
import org.elizsir.domain.repositories.ReservationRepository;
import org.elizsir.enums.Action;
import org.elizsir.events.ReservationEvent;
import org.elizsir.infrastructure.rabbit.EventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements ReservationService {
    private final ReservationMapper reservationMapper;
    private final ReservationRepository reservationRepository;
    private final BookService bookService;
    private final EventPublisher eventPublisher;

    @Override
    @Transactional
    public ReservationResponseDto create(ReservationRequestDto reservationRequestDto, UUID userId) {
        var reservation = reservationMapper.toModel(reservationRequestDto, userId);
        var book = bookService.addReservation(reservation);
        reservation = reservationRepository.save(reservation);

        eventPublisher.publishReservationEvent(new ReservationEvent(reservation.getId(), book.id(), book.name(), reservation.getUserId(), Action.CREATE));

        return reservationMapper.toDto(reservation);
    }

    @Transactional
    @Override
    public void deleteById(UUID id) {
        var reservationOptional = reservationRepository.findById(id);
        if (reservationOptional.isEmpty()){
            throw new ReservationNotFoundException("Reservation with id :" + id + "is not found");
        }

        var reservation = reservationOptional.get();
        var book = bookService.findById(reservation.getBookId());

        reservation.deleteReservation();

        eventPublisher.publishReservationEvent(new ReservationEvent(reservation.getId(), book.id(), book.name(), reservation.getUserId(), Action.DELETE));

        reservationRepository.save(reservation);
    }

    @Override
    public ReservationResponseDto findById(UUID id) {
        var reservationOptional = reservationRepository.findById(id);
        if (reservationOptional.isEmpty()){
            throw new ReservationNotFoundException("Reservation with id :" + id + "is not found");
        }

        var reservation = reservationOptional.get();
        return reservationMapper.toDto(reservation);
    }

    @Override
    public List<ReservationResponseDto> findByUserId(UUID userId) {
        var reservations = reservationRepository.findByUserId(userId);
        return reservations.stream().map(reservationMapper::toDto).toList();
    }

    @Override
    public List<ReservationResponseDto> findByBookId(UUID bookId) {
        var reservations = reservationRepository.findByBookId(bookId);
        return reservations.stream().map(reservationMapper::toDto).toList();
    }

    @Override
    public List<ReservationResponseDto> findAll() {
        var reservations = reservationRepository.findAll();
        return reservations.stream().map(reservationMapper::toDto).toList();
    }

    @Override
    public boolean isOwner(UUID reservationId, UUID userId) {
        var reservation = findById(reservationId);
        return reservation.userId().equals(userId);
    }
}
