package org.elizsir.application.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record BookResponseDto(String name, String author, UUID id, List<ReservationResponseDto>reservations,
                              Instant createdAt, boolean isDeleted) { }
