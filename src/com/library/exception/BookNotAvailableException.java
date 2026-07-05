package com.library.exception;

/**
 * Thrown when attempting to issue a book that is not available.
 */
public class BookNotAvailableException extends Exception {
    public BookNotAvailableException(String message) {
        super(message);
    }
}
