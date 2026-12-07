package dev.erizo.firewall.community;

import java.time.Duration;
import java.time.Instant;

/** Adds up an agent's active playtime from heartbeats; a gap longer than two minutes is a break. */
public record PlaytimeTracker(String agentId, long activeSeconds, Instant lastHeartbeat) {

    public static final Duration MAX_HEARTBEAT_GAP = Duration.ofMinutes(2);
    private static final long SECONDS_PER_MINUTE = 60;

    public PlaytimeTracker {
        if (agentId == null || agentId.isBlank()) {
            throw new IllegalArgumentException("Agent id is required");
        }
        if (activeSeconds < 0) {
            throw new IllegalArgumentException("Active playtime cannot be negative");
        }
    }

    /** A tracker for an agent that has not sent a heartbeat yet. */
    public static PlaytimeTracker start(String agentId) {
        return new PlaytimeTracker(agentId, 0, null);
    }

    /** The tracker after a heartbeat at the given time, counting the gap only when it is not a break. */
    public PlaytimeTracker heartbeatAt(Instant at) {
        if (lastHeartbeat == null) {
            return new PlaytimeTracker(agentId, activeSeconds, at);
        }
        if (at.isBefore(lastHeartbeat)) {
            return this;
        }
        Duration gap = Duration.between(lastHeartbeat, at);
        long counted = gap.compareTo(MAX_HEARTBEAT_GAP) > 0 ? 0 : gap.toSeconds();
        return new PlaytimeTracker(agentId, activeSeconds + counted, at);
    }

    /** Whole minutes of active playtime. */
    public long activeMinutes() {
        return activeSeconds / SECONDS_PER_MINUTE;
    }
}
