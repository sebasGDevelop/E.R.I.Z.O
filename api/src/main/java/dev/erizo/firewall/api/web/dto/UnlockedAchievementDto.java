package dev.erizo.firewall.api.web.dto;

import dev.erizo.firewall.community.UnlockedAchievement;
import java.time.Instant;

/** An achievement an agent unlocked, and when. */
public record UnlockedAchievementDto(String achievementId, String title, Instant unlockedAt) {

    /** The unlocked achievement's id, title and time. */
    public static UnlockedAchievementDto from(UnlockedAchievement unlocked) {
        return new UnlockedAchievementDto(unlocked.achievement().id(), unlocked.achievement().title(),
                unlocked.unlockedAt());
    }
}