package org.elizsir.events;

import org.elizsir.enums.Action;

import java.util.UUID;

public record ReservationEvent(UUID id, UUID bookId, String bookName, UUID userId, Action action) {
}
