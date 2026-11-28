package com.fooddonation.exception;

// Thrown when a user tries to change something that is not theirs (returns 403)
public class ForbiddenException extends RuntimeException {
    public ForbiddenException(String message) {
        super(message);
    }
}
