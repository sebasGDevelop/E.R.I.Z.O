package dev.erizo.firewall.content;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** The data for one level map: its id, name, difficulty, starting bits, theme, tile rows and props. */
public record MapDefinition(
        String id,
        String name,
        Difficulty difficulty,
        int startingBits,
        String theme,
        List<String> rows,
        List<PropPlacement> props) {

    public MapDefinition {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Map id is required");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Map " + id + ": name is required");
        }
        difficulty = difficulty == null ? Difficulty.EASY : difficulty;
        theme = theme == null || theme.isBlank() ? id : theme;
        rows = rows == null ? List.of() : Collections.unmodifiableList(new ArrayList<>(rows));
        props = props == null ? List.of() : Collections.unmodifiableList(new ArrayList<>(props));
    }

    /** A map with default difficulty, starting bits, theme and no props, for tests and bundled content. */
    public MapDefinition(String id, String name, List<String> rows) {
        this(id, name, Difficulty.EASY, DEFAULT_STARTING_BITS, id, rows, List.of());
    }

    public static final int DEFAULT_STARTING_BITS = 100;
}
