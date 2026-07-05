package com.library.exception;

/**
 * Thrown when user provides invalid or malformed input data.
 */
public class InvalidInputException extends Exception {
    public InvalidInputException(String message) {
        super(message);
    }
}
