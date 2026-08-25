package org.elizsir.domain.exceptions;

public class TimeIsBusyException extends RuntimeException {
    public TimeIsBusyException(String message) {
        super(message);
    }
}
