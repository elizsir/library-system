package org.elizsir.domain.entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.elizsir.domain.exceptions.TimeIsBusyException;

import java.time.Instant;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class Book {
    private String name;
    private String author;
    private UUID id;
    private List<Reservation> reservations;
    private Instant createdAt;
    private boolean isDeleted;


    public Book(String name, String author) {
        this.name = name;
        this.author = author;
        this.id = UUID.randomUUID();
        this.reservations = new LinkedList<>();
        this.createdAt = Instant.now();
        this.isDeleted = false;
    }

    public void addReservation(Reservation newReservation){
        for (Reservation reservation : this.reservations){
            if (!reservation.isDeleted()) {
                if (!(reservation.getStartTime().isBefore(newReservation.getStartTime()) && reservation.getFinishTime().isBefore(newReservation.getFinishTime()))
                        || (reservation.getStartTime().isAfter(newReservation.getStartTime()) && reservation.getFinishTime().isAfter(newReservation.getFinishTime()))) {

                    throw new TimeIsBusyException("booking time is not available");
                }
            }
        }

        reservations.add(newReservation);
    }

    public void deleteBook(){
        isDeleted = true;
    }
}
