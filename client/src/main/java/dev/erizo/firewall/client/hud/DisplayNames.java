package dev.erizo.firewall.client.hud;

import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;

/** Turns a constant name such as SPIKE_WALL into the words players read, such as Spike Wall. */
public final class DisplayNames {

    private DisplayNames() {
    }

    /** The readable name of an enum constant. */
    public static String of(Enum<?> constant) {
        return Arrays.stream(constant.name().split("_"))
                .map(word -> word.charAt(0) + word.substring(1).toLowerCase(Locale.ROOT))
                .collect(Collectors.joining(" "));
    }
}
