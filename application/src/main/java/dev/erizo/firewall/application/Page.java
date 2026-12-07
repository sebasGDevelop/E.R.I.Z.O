package dev.erizo.firewall.application;

import java.util.List;
import java.util.function.Function;

/** One page of a collection, with the total number of items in the whole collection. */
public record Page<T>(List<T> content, int page, int size, long totalElements) {

    public Page {
        content = List.copyOf(content);
    }

    /** The requested page of a whole collection; a page past the end is empty. */
    public static <T> Page<T> of(List<T> all, PageQuery query) {
        int from = (int) Math.min((long) query.page() * query.size(), all.size());
        int to = Math.min(from + query.size(), all.size());
        return new Page<>(all.subList(from, to), query.page(), query.size(), all.size());
    }

    /** How many pages the whole collection fills. */
    public int totalPages() {
        return (int) ((totalElements + size - 1) / size);
    }

    /** The same page with every item converted. */
    public <R> Page<R> map(Function<T, R> converter) {
        return new Page<>(content.stream().map(converter).toList(), page, size, totalElements);
    }
}
