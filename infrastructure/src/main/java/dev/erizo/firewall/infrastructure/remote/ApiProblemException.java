package dev.erizo.firewall.infrastructure.remote;

/** Thrown when the API refuses a request with a Problem Details answer. */
public class ApiProblemException extends RuntimeException {

    private final int status;
    private final String type;

    public ApiProblemException(int status, String type, String detail) {
        super(detail);
        this.status = status;
        this.type = type;
    }

    public int status() {
        return status;
    }

    /** The problem type URI, such as /problems/not-found, or an empty text when the answer had none. */
    public String type() {
        return type;
    }

    /** Whether the problem is the given kind, named by the last part of its type URI. */
    public boolean is(String kind) {
        return type.endsWith("/" + kind);
    }
}
