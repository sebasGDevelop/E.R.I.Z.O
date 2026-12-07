package dev.erizo.firewall.application;

import dev.erizo.firewall.community.DailyChallenge;
import dev.erizo.firewall.community.DuplicateDailyMatchException;
import dev.erizo.firewall.community.MatchMode;
import dev.erizo.firewall.community.MatchRecord;
import dev.erizo.firewall.community.MatchStatus;
import dev.erizo.firewall.community.MatchSubmission;
import dev.erizo.firewall.content.MapSource;
import dev.erizo.firewall.content.WaveSource;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Optional;

/** Stores a finished match as pending validation, once per idempotency key and once per daily challenge. */
public final class SubmitMatchUseCase {

    private final MatchRecordRepository matches;
    private final GetProfileUseCase profiles;
    private final MapSource maps;
    private final WaveSource waves;
    private final GetDailyChallengeUseCase dailyChallenges;
    private final AchievementsUseCase achievements;
    private final IdGenerator ids;
    private final Clock clock;

    public SubmitMatchUseCase(MatchRecordRepository matches, GetProfileUseCase profiles, MapSource maps,
            WaveSource waves, GetDailyChallengeUseCase dailyChallenges, AchievementsUseCase achievements,
            IdGenerator ids, Clock clock) {
        this.matches = matches;
        this.profiles = profiles;
        this.maps = maps;
        this.waves = waves;
        this.dailyChallenges = dailyChallenges;
        this.achievements = achievements;
        this.ids = ids;
        this.clock = clock;
    }

    /** Stores the match, or returns the one already stored under the same idempotency key. */
    public MatchRecord submit(MatchSubmission submission, Optional<String> idempotencyKey) {
        Optional<MatchRecord> earlier = idempotencyKey
                .flatMap(key -> matches.findByIdempotencyKey(submission.agentId(), key));
        return earlier.orElseGet(() -> store(submission, idempotencyKey));
    }

    private MatchRecord store(MatchSubmission submission, Optional<String> idempotencyKey) {
        LocalDate today = LocalDate.now(clock);
        requireKnownAgentAndMap(submission);
        if (submission.mode() == MatchMode.DAILY) {
            requireTodaysChallenge(submission, today);
        }
        MatchRecord match = new MatchRecord(ids.next(), submission.agentId(), submission.mapId(), submission.seed(),
                submission.mode(), today, submission.wavesCleared(), submission.nodeIntegrity(),
                submission.clientScore(), MatchStatus.PENDING_VALIDATION, submission.commands());
        matches.save(match, idempotencyKey);
        achievements.unlockEarned(match.agentId());
        return match;
    }

    private void requireKnownAgentAndMap(MatchSubmission submission) {
        profiles.agent(submission.agentId());
        int waveCount = waves.loadWaves(maps.map(submission.mapId()).id()).size();
        if (submission.wavesCleared() > waveCount) {
            throw new IllegalArgumentException("Map " + submission.mapId() + " has only " + waveCount + " waves");
        }
    }

    private void requireTodaysChallenge(MatchSubmission submission, LocalDate today) {
        DailyChallenge challenge = dailyChallenges.challengeFor(today);
        if (!challenge.mapId().equals(submission.mapId()) || !challenge.seed().equals(submission.seed())) {
            throw new IllegalArgumentException("A daily match must use the map and seed of the challenge of " + today);
        }
        if (matches.existsDaily(submission.agentId(), today)) {
            throw new DuplicateDailyMatchException("The agent already played the daily challenge of " + today);
        }
    }
}
