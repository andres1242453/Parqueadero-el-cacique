package com.parqueadero.exception;

public class ParqueaderoException extends Exception {
    public ParqueaderoException(String message) {
        super(message);
    }

    public ParqueaderoException(String message, Throwable cause) {
        super(message, cause);
    }
}
