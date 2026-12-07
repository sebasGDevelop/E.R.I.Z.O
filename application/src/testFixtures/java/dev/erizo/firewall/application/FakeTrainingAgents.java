package dev.erizo.firewall.application;

import dev.erizo.firewall.community.LeaderboardEntry;
import java.util.ArrayList;
import java.util.List;

/** Training agents kept in memory, for tests. */
public final class FakeTrainingAgents implements TrainingAgentRepository {

    private final List<LeaderboardEntry> entries = new ArrayList<>();

    /** Adds a training agent's entry. */
    public void add(LeaderboardEntry entry) {
        entries.add(entry);
    }

    @Override
    public List<LeaderboardEntry> findByMap(String mapId) {
        return entries.stream().filter(entry -> entry.mapId().equals(mapId)).toList();
    }
}