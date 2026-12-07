package dev.erizo.firewall.application;

/** Which page of a collection to return: a zero-based page number and how many items a page holds. */
public record PageQuery(int page, int size) {

    public static final int DEFAULT_SIZE = 20;
    public static final int MAX_SIZE = 100;

    public PageQuery {
        if (page < 0) {
            throw new IllegalArgumentException("Page must be 0 or more");
        }
        if (size < 1 || size > MAX_SIZE) {
            throw new IllegalArgumentException("Size must be between 1 and " + MAX_SIZE);
        }
    }

    /** The first page with the default size. */
    public static PageQuery first() {
        return new PageQuery(0, DEFAULT_SIZE);
    }
}
