package dev.erizo.firewall.infrastructure.local;

import dev.erizo.firewall.application.ProfileRepository;
import dev.erizo.firewall.community.PlaytimeTracker;
import dev.erizo.firewall.community.Profile;
import java.time.Clock;
import java.time.LocalDate;

/** Adds up a profile from the matches of this session; playtime is only tracked by the API. */
public final class InMemoryProfileRepository implements ProfileRepository {

    private final InMemoryMatchRepository matches;
    private final Clock clock;

    public InMemoryProfileRepository(InMemoryMatchRepository matches, Clock clock) {
        this.matches = matches;
        this.clock = clock;
    }

    @Override
    public Profile profile(String agentId) {
        return Profile.of(matches.byAgent(agentId), PlaytimeTracker.start(agentId), LocalDate.now(clock));
    }
}
