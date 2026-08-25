package org.elizsir.infrastructure.postgres.adapters;

import lombok.RequiredArgsConstructor;
import org.elizsir.domain.entities.Reservation;
import org.elizsir.domain.repositories.ReservationRepository;
import org.elizsir.infrastructure.postgres.mappers.ReservationJPAMapper;
import org.elizsir.infrastructure.postgres.repositories.ReservationJPARepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
@Repository
public class ReservationRepositoryAdapter implements ReservationRepository {
    private final ReservationJPARepository reservationJPARepository;
    private final ReservationJPAMapper reservationJPAMapper;

    @Override
    public Reservation save(Reservation reservation) {
        var reservationJPA = reservationJPARepository.save(reservationJPAMapper.toJPA(reservation));
        return reservationJPAMapper.toModel(reservationJPA);
    }

    @Override
    public Optional<Reservation> findById(UUID id) {
        var reservationJPAOptions = reservationJPARepository.findById(id);

        return reservationJPAOptions.map(reservationJPAMapper::toModel);
    }

    @Override
    public List<Reservation> findByUserId(UUID userId) {
        var reservationsJPA = reservationJPARepository.findByUserId(userId);

        return reservationsJPA.stream().map(reservationJPAMapper::toModel).toList();
    }

    @Override
    public List<Reservation> findByBookId(UUID bookId) {
        var reservationsJPA = reservationJPARepository.findByBookId(bookId);

        return reservationsJPA.stream().map(reservationJPAMapper::toModel).toList();
    }

    @Override
    public List<Reservation> findAll() {
        var reservationsJPA = reservationJPARepository.findAll();

        return reservationsJPA.stream().map(reservationJPAMapper::toModel).toList();
    }
}
