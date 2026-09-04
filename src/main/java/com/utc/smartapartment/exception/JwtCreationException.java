package com.utc.smartapartment.exception;

public class JwtCreationException extends RuntimeException {

    public JwtCreationException(String message) {
        super(message);
    }

    public JwtCreationException(String message, Throwable cause) {
        super(message, cause);
    }

}
