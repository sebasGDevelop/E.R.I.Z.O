package dev.erizo.firewall.application;

import dev.erizo.firewall.community.DailyChallenge;
import dev.erizo.firewall.community.DuplicateDailyMatchException;
import dev.erizo.firewall.community.MatchMode;
import dev.erizo.firewall.community.MatchRecord;
import dev.erizo.firewall.community.MatchRejectedException;
import dev.erizo.firewall.community.MatchStatus;
import dev.erizo.firewall.community.MatchSubmission;
import dev.erizo.firewall.content.MapSource;
import dev.erizo.firewall.content.WaveDefinition;
import dev.erizo.firewall.content.WaveSetVersion;
import dev.erizo.firewall.content.WaveSource;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Stores a finished match once per idempotency key and once per daily challenge, after the match validator
 * replays it: validated when the scores agree, rejected otherwise, pending while the validator is unreachable.
 */
public final class SubmitMatchUseCase {

    private static final double STANDARD_MULTIPLIER = 1.0;

    private final MatchRecordRepository matches;
    private final GetProfileUseCase profiles;
    private final MapSource maps;
    private final WaveSource waves;
    private final GetDailyChallengeUseCase dailyChallenges;
    private final AchievementsUseCase achievements;
    private final MatchValidator validator;
    private final IdGenerator ids;
    private final Clock clock;

    public SubmitMatchUseCase(MatchRecordRepository matches, GetProfileUseCase profiles, MapSource maps,
            WaveSource waves, GetDailyChallengeUseCase dailyChallenges, AchievementsUseCase achievements,
            MatchValidator validator, IdGenerator ids, Clock clock) {
        this.matches = matches;
        this.profiles = profiles;
        this.maps = maps;
        this.waves = waves;
        this.dailyChallenges = dailyChallenges;
        this.achievements = achievements;
        this.validator = validator;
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
        List<WaveDefinition> waveSet = requireKnownAgentAndMap(submission);
        double multiplier = submission.mode() == MatchMode.DAILY
                ? requireTodaysChallenge(submission, today).modifier().scoreMultiplier()
                : STANDARD_MULTIPLIER;
        MatchRecord pending = new MatchRecord(ids.next(), submission.agentId(), submission.mapId(), submission.seed(),
                submission.mode(), today, submission.wavesCleared(), submission.nodeIntegrity(),
                submission.clientScore(), MatchStatus.PENDING_VALIDATION, submission.commands());
        Optional<MatchVerdict> verdict = validator.validate(pending, WaveSetVersion.of(waveSet), multiplier);
        MatchRecord match = verdict.map(found -> pending.withStatus(statusFor(found))).orElse(pending);
        matches.save(match, idempotencyKey);
        if (match.status() == MatchStatus.REJECTED) {
            throw new MatchRejectedException(verdict.map(MatchVerdict::reason).orElse("The match was rejected"));
        }
        achievements.unlockEarned(match.agentId());
        return match;
    }

    private static MatchStatus statusFor(MatchVerdict verdict) {
        return verdict.valid() ? MatchStatus.VALIDATED : MatchStatus.REJECTED;
    }

    private List<WaveDefinition> requireKnownAgentAndMap(MatchSubmission submission) {
        profiles.agent(submission.agentId());
        List<WaveDefinition> waveSet = waves.loadWaves(maps.map(submission.mapId()).id());
        if (submission.wavesCleared() > waveSet.size()) {
            throw new IllegalArgumentException("Map " + submission.mapId() + " has only " + waveSet.size() + " waves");
        }
        return waveSet;
    }

    private DailyChallenge requireTodaysChallenge(MatchSubmission submission, LocalDate today) {
        DailyChallenge challenge = dailyChallenges.challengeFor(today);
        if (!challenge.mapId().equals(submission.mapId()) || !challenge.seed().equals(submission.seed())) {
            throw new IllegalArgumentException("A daily match must use the map and seed of the challenge of " + today);
        }
        if (matches.existsDaily(submission.agentId(), today)) {
            throw new DuplicateDailyMatchException("The agent already played the daily challenge of " + today);
        }
        return challenge;
    }
}
