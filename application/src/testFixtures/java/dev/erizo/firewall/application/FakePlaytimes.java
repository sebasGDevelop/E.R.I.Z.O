package dev.erizo.firewall.application;

import dev.erizo.firewall.community.PlaytimeTracker;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Playtime kept in memory, for tests. */
public final class FakePlaytimes implements PlaytimeRepository {

    private final Map<String, PlaytimeTracker> trackers = new HashMap<>();

    @Override
    public Optional<PlaytimeTracker> findByAgent(String agentId) {
        return Optional.ofNullable(trackers.get(agentId));
    }

    @Override
    public void save(PlaytimeTracker tracker) {
        trackers.put(tracker.agentId(), tracker);
    }
}