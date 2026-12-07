package dev.erizo.firewall.api.web.dto;

import dev.erizo.firewall.community.DailyChallenge;
import java.time.LocalDate;

/** The challenge of a day. */
public record DailyChallengeDto(LocalDate date, String mapId, long seed, WaveModifierDto modifier) {

    /** The challenge's day, level, seed and modifier. */
    public static DailyChallengeDto from(DailyChallenge challenge) {
        return new DailyChallengeDto(challenge.date(), challenge.mapId(), challenge.seed().value(),
                WaveModifierDto.from(challenge.modifier()));
    }
}