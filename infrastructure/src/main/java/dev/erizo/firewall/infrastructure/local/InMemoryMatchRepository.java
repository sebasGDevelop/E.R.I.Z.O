package dev.erizo.firewall.infrastructure.local;

import dev.erizo.firewall.application.MatchRepository;
import dev.erizo.firewall.community.DuplicateDailyMatchException;
import dev.erizo.firewall.community.MatchMode;
import dev.erizo.firewall.community.MatchNotDraftException;
import dev.erizo.firewall.community.MatchRecord;
import dev.erizo.firewall.community.MatchStatus;
import dev.erizo.firewall.community.MatchSubmission;
import dev.erizo.firewall.community.UnknownMatchException;
import java.time.Clock;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Keeps the matches of this session in memory, with the same rules the API applies. */
public final class InMemoryMatchRepository implements MatchRepository {

    private final Clock clock;
    private final Map<String, MatchRecord> matches = new LinkedHashMap<>();
    private final Map<String, String> idsByKey = new HashMap<>();

    public InMemoryMatchRepository(Clock clock) {
        this.clock = clock;
    }

    @Override
    public MatchRecord submit(MatchSubmission submission, Optional<String> idempotencyKey) {
        Optional<MatchRecord> earlier = idempotencyKey
                .map(key -> idsByKey.get(submission.agentId() + "/" + key))
                .map(matches::get);
        return earlier.orElseGet(() -> store(submission, idempotencyKey));
    }

    @Override
    public Optional<MatchRecord> find(String matchId) {
        return Optional.ofNullable(matches.get(matchId));
    }

    @Override
    public void deleteDraft(String matchId) {
        MatchRecord match = find(matchId).orElseThrow(() -> new UnknownMatchException("Unknown match: " + matchId));
        if (!match.isDraft()) {
            throw new MatchNotDraftException("Only a match pending validation can be deleted");
        }
        matches.remove(matchId);
    }

    /** Every match the agent played this session, oldest first. */
    public List<MatchRecord> byAgent(String agentId) {
        return matches.values().stream().filter(match -> match.agentId().equals(agentId)).toList();
    }

    private MatchRecord store(MatchSubmission submission, Optional<String> idempotencyKey) {
        LocalDate today = LocalDate.now(clock);
        if (submission.mode() == MatchMode.DAILY && playedDaily(submission.agentId(), today)) {
            throw new DuplicateDailyMatchException("The agent already played the daily challenge of " + today);
        }
        MatchRecord match = new MatchRecord("local-" + (matches.size() + 1), submission.agentId(), submission.mapId(),
                submission.seed(), submission.mode(), today, submission.wavesCleared(), submission.nodeIntegrity(),
                submission.clientScore(), MatchStatus.PENDING_VALIDATION, submission.commands());
        matches.put(match.id(), match);
        idempotencyKey.ifPresent(key -> idsByKey.put(match.agentId() + "/" + key, match.id()));
        return match;
    }

    private boolean playedDaily(String agentId, LocalDate day) {
        return byAgent(agentId).stream().anyMatch(match -> match.mode() == MatchMode.DAILY && match.date().equals(day));
    }
}
