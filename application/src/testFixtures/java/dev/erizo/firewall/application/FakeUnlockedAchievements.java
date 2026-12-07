package dev.erizo.firewall.application;

import dev.erizo.firewall.community.UnlockedAchievement;
import java.util.ArrayList;
import java.util.List;

/** Unlocked achievements kept in memory, for tests. */
public final class FakeUnlockedAchievements implements UnlockedAchievementRepository {

    private final List<UnlockedAchievement> unlocked = new ArrayList<>();

    @Override
    public List<UnlockedAchievement> findByAgent(String agentId) {
        return unlocked.stream().filter(entry -> entry.agentId().equals(agentId)).toList();
    }

    @Override
    public void save(UnlockedAchievement achievement) {
        unlocked.add(achievement);
    }
}