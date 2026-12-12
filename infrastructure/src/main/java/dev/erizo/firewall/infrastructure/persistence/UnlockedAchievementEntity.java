package dev.erizo.firewall.infrastructure.persistence;

import dev.erizo.firewall.community.Achievement;
import dev.erizo.firewall.community.UnlockedAchievement;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;

/** An unlocked achievement row; an agent unlocks each achievement once. */
@Entity
@Table(name = "unlocked_achievements",
        uniqueConstraints = @UniqueConstraint(name = "uk_unlocked_once", columnNames = {"agent_id", "achievement_id"}))
class UnlockedAchievementEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "agent_id", nullable = false, length = 64)
    private String agentId;

    @Column(name = "achievement_id", nullable = false, length = 64)
    private String achievementId;

    @Column(name = "unlocked_at", nullable = false)
    private Instant unlockedAt;

    protected UnlockedAchievementEntity() {
    }

    static UnlockedAchievementEntity from(UnlockedAchievement unlocked) {
        UnlockedAchievementEntity entity = new UnlockedAchievementEntity();
        entity.agentId = unlocked.agentId();
        entity.achievementId = unlocked.achievement().id();
        entity.unlockedAt = unlocked.unlockedAt();
        return entity;
    }

    UnlockedAchievement toUnlocked() {
        Achievement achievement = Achievement.fromId(achievementId)
                .orElseThrow(() -> new IllegalStateException("Stored achievement is no longer known: " + achievementId));
        return new UnlockedAchievement(agentId, achievement, unlockedAt);
    }
}
