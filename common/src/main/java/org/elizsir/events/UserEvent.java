package org.elizsir.events;

import org.elizsir.enums.Action;
import org.elizsir.enums.UserRole;

import java.util.UUID;

public record UserEvent(UUID id, String name, UserRole role, Action action) {
}
