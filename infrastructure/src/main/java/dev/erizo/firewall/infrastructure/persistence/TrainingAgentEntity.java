package dev.erizo.firewall.infrastructure.persistence;

import dev.erizo.firewall.community.LeaderboardEntry;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

/** A seeded training agent row: a built-in rival's result on one level. */
@Entity
@Table(name = "training_agents", indexes = @Index(name = "ix_training_agents_map", columnList = "map_id"))
class TrainingAgentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "map_id", nullable = false, length = 64)
    private String mapId;

    @Column(name = "agent_name", nullable = false, length = 64)
    private String agentName;

    @Column(name = "waves_cleared", nullable = false)
    private int wavesCleared;

    @Column(name = "node_integrity", nullable = false)
    private int nodeIntegrity;

    @Column(nullable = false)
    private long score;

    protected TrainingAgentEntity() {
    }

    static TrainingAgentEntity from(LeaderboardEntry entry) {
        TrainingAgentEntity entity = new TrainingAgentEntity();
        entity.mapId = entry.mapId();
        entity.agentName = entry.agentName();
        entity.wavesCleared = entry.wavesCleared();
        entity.nodeIntegrity = entry.nodeIntegrity();
        entity.score = entry.score();
        return entity;
    }

    LeaderboardEntry toEntry() {
        return LeaderboardEntry.trainingAgent(agentName, mapId, wavesCleared, nodeIntegrity, score);
    }
}
