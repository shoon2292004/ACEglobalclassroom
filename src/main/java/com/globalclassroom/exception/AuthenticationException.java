package com.globalclassroom.exception;

/**
 * Thrown when login credentials are invalid or an account is not active.
 */
public class AuthenticationException extends RuntimeException {

    private static final long serialVersionUID = 1L;

	public AuthenticationException(String message) {
        super(message);
    }
}
