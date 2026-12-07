package dev.erizo.firewall.api.web.dto;

import dev.erizo.firewall.community.Profile;

/** An agent's profile as the API shows it. */
public record ProfileDto(long activeMinutes, int matches, int wins, long bestScore, int dailyStreak) {

    /** The profile's figures. */
    public static ProfileDto from(Profile profile) {
        return new ProfileDto(profile.activeMinutes(), profile.matches(), profile.wins(), profile.bestScore(),
                profile.dailyStreak());
    }
}