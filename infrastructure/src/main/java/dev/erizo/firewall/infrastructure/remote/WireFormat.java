package dev.erizo.firewall.infrastructure.remote;

import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;

/** The API's names for enum values: lowercase words joined by dashes, and camel case for command types. */
final class WireFormat {

    private WireFormat() {
    }

    static String of(Enum<?> constant) {
        return constant.name().toLowerCase(Locale.ROOT).replace('_', '-');
    }

    static String camelCaseOf(Enum<?> constant) {
        String[] words = constant.name().toLowerCase(Locale.ROOT).split("_");
        return words[0] + Arrays.stream(words).skip(1)
                .map(word -> Character.toUpperCase(word.charAt(0)) + word.substring(1))
                .collect(Collectors.joining());
    }

    static <E extends Enum<E>> E parse(Class<E> type, String value) {
        return Arrays.stream(type.getEnumConstants())
                .filter(constant -> of(constant).equals(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("The API sent an unknown " + type.getSimpleName()
                        + ": " + value));
    }
}
