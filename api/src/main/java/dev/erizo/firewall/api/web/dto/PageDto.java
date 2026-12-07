package dev.erizo.firewall.api.web.dto;

import dev.erizo.firewall.application.Page;
import java.util.List;
import java.util.function.Function;

/** One page of a collection with its position and the size of the whole collection. */
public record PageDto<T>(List<T> content, int page, int size, long totalElements, int totalPages) {

    /** The page with every item converted for the wire. */
    public static <S, T> PageDto<T> from(Page<S> page, Function<S, T> converter) {
        Page<T> converted = page.map(converter);
        return new PageDto<>(converted.content(), converted.page(), converted.size(), converted.totalElements(),
                converted.totalPages());
    }
}
