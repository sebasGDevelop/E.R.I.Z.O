package dev.erizo.firewall.community;

import dev.erizo.firewall.shared.Seed;
import java.util.List;

/** A finished match as an agent reports it: level, seed, mode, the result it reached and its commands. */
public record MatchSubmission(
        String agentId,
        String mapId,
        Seed seed,
        MatchMode mode,
        int wavesCleared,
        int nodeIntegrity,
        long clientScore,
        List<RecordedCommand> commands) {

    public static final int MAX_COMMANDS = 10_000;

    public MatchSubmission {
        if (agentId == null || agentId.isBlank()) {
            throw new IllegalArgumentException("Agent id is required");
        }
        if (mapId == null || mapId.isBlank()) {
            throw new IllegalArgumentException("Map id is required");
        }
        if (seed == null || seed.value() < 0) {
            throw new IllegalArgumentException("Seed is required and cannot be negative");
        }
        if (mode == null) {
            throw new IllegalArgumentException("Mode is required");
        }
        commands = commands == null ? List.of() : List.copyOf(commands);
        if (commands.size() > MAX_COMMANDS) {
            throw new IllegalArgumentException("A match holds at most " + MAX_COMMANDS + " commands");
        }
    }
}
