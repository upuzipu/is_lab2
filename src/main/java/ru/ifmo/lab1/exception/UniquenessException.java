package ru.ifmo.lab1.exception;

public class UniquenessException extends RuntimeException {

    public UniquenessException(String message) {
        super(message);
    }

    public UniquenessException(String message, Throwable cause) {
        super(message, cause);
    }
}
