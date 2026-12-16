package dev.erizo.firewall.community;

import dev.erizo.firewall.defense.NodeIntegrity;
import dev.erizo.firewall.shared.Seed;
import java.time.LocalDate;
import java.util.List;

/** A finished match an agent submitted: where and how it was played, its result and its commands. */
public record MatchRecord(
        String id,
        String agentId,
        String mapId,
        Seed seed,
        MatchMode mode,
        LocalDate date,
        int wavesCleared,
        int nodeIntegrity,
        long score,
        MatchStatus status,
        List<RecordedCommand> commands) {

    public MatchRecord {
        requireText(id, "Match id");
        requireText(agentId, "Agent id");
        requireText(mapId, "Map id");
        requirePresent(seed, "Seed");
        requirePresent(mode, "Mode");
        requirePresent(date, "Date");
        requirePresent(status, "Status");
        if (wavesCleared < 0) {
            throw new IllegalArgumentException("Waves cleared cannot be negative");
        }
        if (nodeIntegrity < 0 || nodeIntegrity > NodeIntegrity.STARTING_VALUE) {
            throw new IllegalArgumentException("Node integrity must be between 0 and " + NodeIntegrity.STARTING_VALUE);
        }
        if (score < 0) {
            throw new IllegalArgumentException("Score cannot be negative");
        }
        commands = commands == null ? List.of() : List.copyOf(commands);
    }

    /** The same match with another validation status. */
    public MatchRecord withStatus(MatchStatus newStatus) {
        return new MatchRecord(id, agentId, mapId, seed, mode, date, wavesCleared, nodeIntegrity, score, newStatus,
                commands);
    }

    /** Whether the Central Node still stood when the match ended, which is how a finished match is won. */
    public boolean won() {
        return nodeIntegrity > 0;
    }

    /** Whether the match still waits for validation and so may be withdrawn. */
    public boolean isDraft() {
        return status == MatchStatus.PENDING_VALIDATION;
    }

    /** Whether the match counts for the profile and the leaderboards. */
    public boolean counts() {
        return status != MatchStatus.REJECTED;
    }

    private static void requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " is required");
        }
    }

    private static void requirePresent(Object value, String name) {
        if (value == null) {
            throw new IllegalArgumentException(name + " is required");
        }
    }
}
