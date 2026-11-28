package com.fooddonation.exception;

// Thrown when the action is no longer possible, e.g. the donation was already requested (returns 409)
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
