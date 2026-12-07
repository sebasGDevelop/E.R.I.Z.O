package dev.erizo.firewall.api.web;

import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;

/** Converts enum constants to and from the names the API uses on the wire, such as spike-wall or placeTower. */
public final class WireNames {

    private WireNames() {
    }

    /** The lowercase dashed name of a constant: SPIKE_WALL becomes spike-wall. */
    public static String of(Enum<?> constant) {
        return constant.name().toLowerCase(Locale.ROOT).replace('_', '-');
    }

    /** The camel case name of a constant: PLACE_TOWER becomes placeTower. */
    public static String camelCaseOf(Enum<?> constant) {
        String[] words = constant.name().toLowerCase(Locale.ROOT).split("_");
        return words[0] + Arrays.stream(words).skip(1).map(WireNames::capitalized).collect(Collectors.joining());
    }

    /** The readable title of a constant: SPIKE_WALL becomes Spike Wall. */
    public static String titleOf(Enum<?> constant) {
        return Arrays.stream(constant.name().toLowerCase(Locale.ROOT).split("_"))
                .map(WireNames::capitalized)
                .collect(Collectors.joining(" "));
    }

    /** The constant whose dashed name is the given value, rejecting a missing or unknown value. */
    public static <E extends Enum<E>> E parse(Class<E> type, String value, String field) {
        return parseWith(type, value, field, false);
    }

    /** The constant whose camel case name is the given value, rejecting a missing or unknown value. */
    public static <E extends Enum<E>> E parseCamelCase(Class<E> type, String value, String field) {
        return parseWith(type, value, field, true);
    }

    private static <E extends Enum<E>> E parseWith(Class<E> type, String value, String field, boolean camelCase) {
        RequestFields.required(value, field);
        return Arrays.stream(type.getEnumConstants())
                .filter(constant -> value.equals(camelCase ? camelCaseOf(constant) : of(constant)))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown " + field + ": " + value));
    }

    private static String capitalized(String word) {
        return word.isEmpty() ? word : Character.toUpperCase(word.charAt(0)) + word.substring(1);
    }
}
