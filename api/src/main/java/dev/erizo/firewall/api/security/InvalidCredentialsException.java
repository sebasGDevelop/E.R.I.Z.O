package dev.erizo.firewall.api.security;

/** A login or refresh that does not prove who the agent is. */
public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException(String message) {
        super(message);
    }
}
