package dev.erizo.firewall.community;

/** Thrown when no match has the requested id. */
public class UnknownMatchException extends RuntimeException {

    public UnknownMatchException(String message) {
        super(message);
    }
}
