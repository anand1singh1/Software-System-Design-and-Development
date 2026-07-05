package com.library.exception;

/**
 * Thrown when attempting to add a record with a duplicate ID.
 */
public class DuplicateRecordException extends Exception {
    public DuplicateRecordException(String message) {
        super(message);
    }
}
