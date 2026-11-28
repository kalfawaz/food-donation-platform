package com.fooddonation.exception;

// Thrown when something the user asked for does not exist (returns 404)
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
