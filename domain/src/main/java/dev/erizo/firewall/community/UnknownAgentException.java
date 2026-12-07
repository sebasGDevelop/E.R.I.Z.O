package dev.erizo.firewall.community;

/** Thrown when no agent has the requested id. */
public class UnknownAgentException extends RuntimeException {

    public UnknownAgentException(String message) {
        super(message);
    }
}
