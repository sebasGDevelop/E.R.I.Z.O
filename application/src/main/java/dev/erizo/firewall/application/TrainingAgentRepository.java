package dev.erizo.firewall.application;

import dev.erizo.firewall.community.LeaderboardEntry;
import java.util.List;

/** Supplies the built-in training agents that keep a level's boards company. */
public interface TrainingAgentRepository {

    /** The training agents' entries on the map. */
    List<LeaderboardEntry> findByMap(String mapId);
}