package dev.erizo.firewall.application;

import dev.erizo.firewall.community.PlaytimeTracker;
import java.util.Optional;

/** Stores each agent's active playtime. */
public interface PlaytimeRepository {

    /** The agent's playtime, if they have sent a heartbeat. */
    Optional<PlaytimeTracker> findByAgent(String agentId);

    /** Stores the agent's playtime, replacing the previous one. */
    void save(PlaytimeTracker tracker);
}