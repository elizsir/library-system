package org.elizsir.infrastructure.exceptions;

public class RabbitException extends RuntimeException {
    public RabbitException(String message) {
        super(message);
    }
}
