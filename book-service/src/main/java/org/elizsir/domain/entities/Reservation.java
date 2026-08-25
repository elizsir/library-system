package org.elizsir.domain.entities;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class Reservation {
    private UUID id;
    private UUID userId;
    private UUID bookId;
    private LocalDate startTime;
    private LocalDate finishTime;
    private Instant createdAt;
    private boolean isDeleted;

    public Reservation(UUID userId, UUID bookId, LocalDate startTime, LocalDate finishTime) {
        this.id = UUID.randomUUID();
        this.userId = userId;
        this.bookId = bookId;
        this.startTime = startTime;
        this.finishTime = finishTime;
        this.createdAt = Instant.now();
        this.isDeleted = false;
    }

    public void deleteReservation(){
        isDeleted = true;
    }
}