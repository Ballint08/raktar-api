package io.github.ballint08.raktar.common;

/** The request is valid, but clashes with the current state (duplicate SKU, product in use...). */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
