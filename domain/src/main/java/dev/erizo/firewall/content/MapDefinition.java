package dev.erizo.firewall.content;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** The data for one level map: its id, display name and tile rows, top row first. */
public record MapDefinition(String id, String name, List<String> rows) {

    public MapDefinition {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Map id is required");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Map " + id + ": name is required");
        }
        rows = rows == null ? List.of() : Collections.unmodifiableList(new ArrayList<>(rows));
    }
}
