package org.elizsir.application.dto.request;

import java.time.LocalDate;
import java.util.UUID;

public record ReservationRequestDto(UUID bookId, LocalDate startTime, LocalDate finishTime) { }
