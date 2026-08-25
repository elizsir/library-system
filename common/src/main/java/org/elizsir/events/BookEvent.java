package org.elizsir.events;

import org.elizsir.enums.Action;

import java.util.UUID;

public record BookEvent(UUID id, String name, Action action) {
}
