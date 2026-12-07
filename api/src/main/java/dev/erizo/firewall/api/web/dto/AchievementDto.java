package dev.erizo.firewall.api.web.dto;

import dev.erizo.firewall.community.Achievement;

/** An achievement an agent can unlock. */
public record AchievementDto(String id, String title, String condition) {

    /** The achievement's id, title and condition. */
    public static AchievementDto from(Achievement achievement) {
        return new AchievementDto(achievement.id(), achievement.title(), achievement.condition());
    }
}