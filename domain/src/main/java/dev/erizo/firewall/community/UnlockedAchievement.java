package dev.erizo.firewall.community;

import java.time.Instant;

/** An achievement an agent unlocked, and when. */
public record UnlockedAchievement(String agentId, Achievement achievement, Instant unlockedAt) {

    public UnlockedAchievement {
        if (agentId == null || agentId.isBlank()) {
            throw new IllegalArgumentException("Agent id is required");
        }
        if (achievement == null || unlockedAt == null) {
            throw new IllegalArgumentException("Unlocked achievement of " + agentId + " needs an achievement and a time");
        }
    }
}
