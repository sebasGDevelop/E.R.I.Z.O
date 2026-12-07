package dev.erizo.firewall.community;

/** Thrown when an agent submits a second daily challenge match for the same day. */
public class DuplicateDailyMatchException extends RuntimeException {

    public DuplicateDailyMatchException(String message) {
        super(message);
    }
}
