package org.elizsir.application.dto.response;

import java.time.Instant;
import java.util.UUID;

public record UserResponseDto(String name, UUID id, String userRole, Instant createdAt, boolean isDeleted) { }
