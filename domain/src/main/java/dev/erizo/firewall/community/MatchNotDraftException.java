package dev.erizo.firewall.community;

/** Thrown when a match that is no longer pending validation is withdrawn. */
public class MatchNotDraftException extends RuntimeException {

    public MatchNotDraftException(String message) {
        super(message);
    }
}
