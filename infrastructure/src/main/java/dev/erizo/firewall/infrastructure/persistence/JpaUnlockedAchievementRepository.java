package dev.erizo.firewall.infrastructure.persistence;

import dev.erizo.firewall.application.UnlockedAchievementRepository;
import dev.erizo.firewall.community.UnlockedAchievement;
import java.util.List;

/** Stores unlocked achievements in the database. */
public final class JpaUnlockedAchievementRepository implements UnlockedAchievementRepository {

    private final UnlockedAchievementRows rows;

    JpaUnlockedAchievementRepository(UnlockedAchievementRows rows) {
        this.rows = rows;
    }

    @Override
    public List<UnlockedAchievement> findByAgent(String agentId) {
        return rows.findByAgentIdOrderByUnlockedAtAscIdAsc(agentId).stream()
                .map(UnlockedAchievementEntity::toUnlocked)
                .toList();
    }

    @Override
    public void save(UnlockedAchievement unlocked) {
        rows.save(UnlockedAchievementEntity.from(unlocked));
    }
}