package dev.erizo.firewall.application;

import dev.erizo.firewall.community.DailyChallenge;
import dev.erizo.firewall.community.DailyChallengeNotPublishedException;
import dev.erizo.firewall.community.DailyChallengeProvider;
import dev.erizo.firewall.content.MapDefinition;
import dev.erizo.firewall.content.MapSource;
import java.time.Clock;
import java.time.LocalDate;

/** Serves the daily challenge of a day that has already come, the same for every agent. */
public final class GetDailyChallengeUseCase {

    private final DailyChallengeProvider provider;
    private final MapSource maps;
    private final Clock clock;

    public GetDailyChallengeUseCase(DailyChallengeProvider provider, MapSource maps, Clock clock) {
        this.provider = provider;
        this.maps = maps;
        this.clock = clock;
    }

    /** The challenge of the given day, rejecting a day after today. */
    public DailyChallenge challengeFor(LocalDate date) {
        if (date.isAfter(currentDate())) {
            throw new DailyChallengeNotPublishedException("The daily challenge of " + date + " is not published yet");
        }
        return provider.challengeFor(date, maps.maps().stream().map(MapDefinition::id).toList());
    }

    /** Today's challenge. */
    public DailyChallenge today() {
        return challengeFor(currentDate());
    }

    private LocalDate currentDate() {
        return LocalDate.now(clock);
    }
}
