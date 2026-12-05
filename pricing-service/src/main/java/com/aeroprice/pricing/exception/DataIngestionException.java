
package com.aeroprice.pricing.exception;

public class DataIngestionException extends RuntimeException {

    public DataIngestionException(String message) {
        super(message);
    }

    public DataIngestionException(
            String message, Throwable cause) {
        super(message, cause);
    }
}
