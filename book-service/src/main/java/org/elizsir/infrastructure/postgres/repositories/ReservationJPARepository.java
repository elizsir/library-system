package org.elizsir.infrastructure.postgres.repositories;

import org.elizsir.infrastructure.postgres.entities.ReservationJPA;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ReservationJPARepository extends JpaRepository<ReservationJPA, UUID> {
    List<ReservationJPA> findByUserId(UUID userId);
    List<ReservationJPA> findByBookId(UUID userId);
}
