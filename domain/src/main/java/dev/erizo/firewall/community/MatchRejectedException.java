package dev.erizo.firewall.community;

/** A submitted match whose replay did not reach its score or that holds an illegal command. */
public class MatchRejectedException extends RuntimeException {

    public MatchRejectedException(String message) {
        super(message);
    }
}
