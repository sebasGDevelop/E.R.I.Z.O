package dev.erizo.firewall.community;

/** Thrown when another agent already uses an alias, ignoring case. */
public class AliasTakenException extends RuntimeException {

    public AliasTakenException(String message) {
        super(message);
    }
}
