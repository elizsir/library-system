package org.elizsir.domain.repositories;

import org.elizsir.domain.entities.Reservation;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReservationRepository {
    Reservation save(Reservation reservation);
    Optional<Reservation> findById(UUID id);
    List<Reservation> findByUserId(UUID userId);
    List<Reservation> findByBookId(UUID bookId);
    List<Reservation> findAll();
}
