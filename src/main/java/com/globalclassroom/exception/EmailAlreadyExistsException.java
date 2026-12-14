package com.globalclassroom.exception;

/**
 * Thrown when attempting to register with an email address that already exists.
 */
public class EmailAlreadyExistsException extends RuntimeException {

    private static final long serialVersionUID = 1L;

	public EmailAlreadyExistsException(String message) {
        super(message);
    }
}
