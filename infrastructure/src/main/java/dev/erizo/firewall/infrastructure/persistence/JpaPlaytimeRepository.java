package dev.erizo.firewall.infrastructure.persistence;

import dev.erizo.firewall.application.PlaytimeRepository;
import dev.erizo.firewall.community.PlaytimeTracker;
import java.util.Optional;

/** Stores each agent's active playtime in the database. */
public final class JpaPlaytimeRepository implements PlaytimeRepository {

    private final PlaytimeRows rows;

    JpaPlaytimeRepository(PlaytimeRows rows) {
        this.rows = rows;
    }

    @Override
    public Optional<PlaytimeTracker> findByAgent(String agentId) {
        return rows.findById(agentId).map(PlaytimeEntity::toTracker);
    }

    @Override
    public void save(PlaytimeTracker tracker) {
        rows.save(PlaytimeEntity.from(tracker));
    }
}