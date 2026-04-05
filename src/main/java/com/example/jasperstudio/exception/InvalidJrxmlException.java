package com.example.jasperstudio.exception;

public class InvalidJrxmlException extends ConversionException {
    public InvalidJrxmlException(String message) {
        super(message);
    }

    public InvalidJrxmlException(String message, Throwable cause) {
        super(message, cause);
    }
}
