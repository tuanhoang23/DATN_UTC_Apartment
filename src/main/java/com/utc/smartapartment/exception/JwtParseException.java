package com.utc.smartapartment.exception;

public class JwtParseException extends RuntimeException {
    public JwtParseException(String message, Throwable cause) {
        super(message, cause);
    }
}
