package org.elizsir.application.exceptions;

public class WrongSystemPasswordException extends RuntimeException {
    public WrongSystemPasswordException(String message) {
        super(message);
    }
}
