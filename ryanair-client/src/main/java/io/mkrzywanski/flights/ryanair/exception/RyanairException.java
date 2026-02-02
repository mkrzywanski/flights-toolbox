package io.mkrzywanski.flights.ryanair.exception;

/**
 * Exception thrown when Ryanair API returns an error or request fails.
 */
public class RyanairException extends RuntimeException {

    public RyanairException(String message) {
        super("Ryanair API: " + message);
    }

    public RyanairException(String message, Throwable cause) {
        super("Ryanair API: " + message, cause);
    }

    public RyanairException(Throwable cause) {
        super("Ryanair API error", cause);
    }
}
