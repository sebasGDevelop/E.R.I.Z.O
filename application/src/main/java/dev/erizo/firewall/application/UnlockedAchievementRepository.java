package dev.erizo.firewall.application;

import dev.erizo.firewall.community.UnlockedAchievement;
import java.util.List;

/** Stores the achievements agents have unlocked. */
public interface UnlockedAchievementRepository {

    /** The agent's unlocked achievements, oldest first. */
    List<UnlockedAchievement> findByAgent(String agentId);

    /** Stores a newly unlocked achievement. */
    void save(UnlockedAchievement unlocked);
}