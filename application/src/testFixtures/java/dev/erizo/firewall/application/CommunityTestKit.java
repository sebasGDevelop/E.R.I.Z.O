package dev.erizo.firewall.application;

import dev.erizo.firewall.community.DailyChallengeProvider;
import java.time.Instant;

/** Every community use case wired to in-memory fakes and a clock tests can move. */
public final class CommunityTestKit {

    public static final Instant NOW = Instant.parse("2026-12-09T10:00:00Z");
    public static final String SECRET = "test-secret";

    public final MutableClock clock = new MutableClock(NOW);
    public final SequentialIds ids = new SequentialIds();
    public final FakeContent content = new FakeContent();
    public final FakeAgentProfiles agents = new FakeAgentProfiles();
    public final FakeMatchRecords matches = new FakeMatchRecords();
    public final FakePlaytimes playtimes = new FakePlaytimes();
    public final FakeUnlockedAchievements unlocked = new FakeUnlockedAchievements();
    public final FakeTrainingAgents trainingAgents = new FakeTrainingAgents();
    public final FakeMatchValidator validator = new FakeMatchValidator();

    public final RegisterAgentUseCase registerAgent = new RegisterAgentUseCase(agents, ids, clock);
    public final GetProfileUseCase profiles = new GetProfileUseCase(agents, matches, playtimes, clock);
    public final AchievementsUseCase achievements = new AchievementsUseCase(profiles, unlocked, clock);
    public final RecordHeartbeatUseCase heartbeats = new RecordHeartbeatUseCase(profiles, playtimes, achievements, clock);
    public final GetContentUseCase contentQueries = new GetContentUseCase(content, content);
    public final GetDailyChallengeUseCase dailyChallenges =
            new GetDailyChallengeUseCase(new DailyChallengeProvider(SECRET), content, clock);
    public final SubmitMatchUseCase submitMatch = new SubmitMatchUseCase(
            matches, profiles, content, content, dailyChallenges, achievements, validator, ids, clock);
    public final GetMatchUseCase getMatch = new GetMatchUseCase(matches);
    public final DeleteDraftMatchUseCase deleteDraftMatch = new DeleteDraftMatchUseCase(getMatch, matches);
    public final GetLeaderboardPageUseCase leaderboards =
            new GetLeaderboardPageUseCase(matches, agents, trainingAgents, profiles, content, clock);
}