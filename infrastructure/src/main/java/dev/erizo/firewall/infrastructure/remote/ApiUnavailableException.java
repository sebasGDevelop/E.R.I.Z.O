package dev.erizo.firewall.infrastructure.remote;

/** Thrown when the API cannot be reached or fails on its side, so the game should use what it has locally. */
public class ApiUnavailableException extends RuntimeException {

    public ApiUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }

    public ApiUnavailableException(String message) {
        super(message);
    }
}
