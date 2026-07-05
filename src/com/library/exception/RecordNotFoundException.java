package com.library.exception;

/**
 * Thrown when a requested record (book, member, or loan) cannot be found.
 */
public class RecordNotFoundException extends Exception {
    public RecordNotFoundException(String message) {
        super(message);
    }
}
