package org.elizsir.application.dto.response;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record ReservationResponseDto(UUID id, UUID userId, UUID bookId, LocalDate startTime
        , LocalDate finishTime, Instant createdAt, boolean isDeleted) { }
