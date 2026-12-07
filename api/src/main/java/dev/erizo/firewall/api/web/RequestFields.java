package dev.erizo.firewall.api.web;

/** Checks the fields a request body has to carry. */
public final class RequestFields {

    private RequestFields() {
    }

    /** The value, rejecting a missing one with a message naming the field. */
    public static <T> T required(T value, String field) {
        if (value == null) {
            throw new IllegalArgumentException(field + " is required");
        }
        return value;
    }
}
