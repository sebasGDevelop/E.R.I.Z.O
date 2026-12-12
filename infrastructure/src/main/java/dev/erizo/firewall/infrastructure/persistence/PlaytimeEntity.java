package dev.erizo.firewall.infrastructure.persistence;

import dev.erizo.firewall.community.PlaytimeTracker;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/** An agent's active playtime row. */
@Entity
@Table(name = "playtimes")
class PlaytimeEntity {

    @Id
    @Column(name = "agent_id", length = 64)
    private String agentId;

    @Column(name = "active_seconds", nullable = false)
    private long activeSeconds;

    @Column(name = "last_heartbeat")
    private Instant lastHeartbeat;

    protected PlaytimeEntity() {
    }

    static PlaytimeEntity from(PlaytimeTracker tracker) {
        PlaytimeEntity entity = new PlaytimeEntity();
        entity.agentId = tracker.agentId();
        entity.activeSeconds = tracker.activeSeconds();
        entity.lastHeartbeat = tracker.lastHeartbeat();
        return entity;
    }

    PlaytimeTracker toTracker() {
        return new PlaytimeTracker(agentId, activeSeconds, lastHeartbeat);
    }
}
