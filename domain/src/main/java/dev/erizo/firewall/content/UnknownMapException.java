package dev.erizo.firewall.content;

/** Thrown when no level has the requested map id. */
public class UnknownMapException extends RuntimeException {

    public UnknownMapException(String message) {
        super(message);
    }
}
