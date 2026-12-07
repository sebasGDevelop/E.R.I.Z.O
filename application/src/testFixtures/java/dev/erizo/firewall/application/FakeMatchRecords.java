package dev.erizo.firewall.application;

import dev.erizo.firewall.community.DuplicateDailyMatchException;
import dev.erizo.firewall.community.MatchMode;
import dev.erizo.firewall.community.MatchRecord;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Matches kept in memory, for tests; a second daily match of a day is refused like the database does. */
public final class FakeMatchRecords implements MatchRecordRepository {

    private final Map<String, MatchRecord> matches = new LinkedHashMap<>();
    private final Map<String, String> idsByKey = new LinkedHashMap<>();

    @Override
    public void save(MatchRecord match, Optional<String> idempotencyKey) {
        if (match.mode() == MatchMode.DAILY && existsDaily(match.agentId(), match.date())) {
            throw new DuplicateDailyMatchException("The agent already played the daily challenge of " + match.date());
        }
        matches.put(match.id(), match);
        idempotencyKey.ifPresent(key -> idsByKey.put(match.agentId() + "/" + key, match.id()));
    }

    @Override
    public Optional<MatchRecord> findById(String matchId) {
        return Optional.ofNullable(matches.get(matchId));
    }

    @Override
    public Optional<MatchRecord> findByIdempotencyKey(String agentId, String idempotencyKey) {
        return Optional.ofNullable(idsByKey.get(agentId + "/" + idempotencyKey)).map(matches::get);
    }

    @Override
    public List<MatchRecord> findByAgent(String agentId) {
        return matches.values().stream().filter(match -> match.agentId().equals(agentId)).toList();
    }

    @Override
    public List<MatchRecord> findByMap(String mapId) {
        return matches.values().stream().filter(match -> match.mapId().equals(mapId)).toList();
    }

    @Override
    public boolean existsDaily(String agentId, LocalDate date) {
        return findByAgent(agentId).stream().anyMatch(match -> match.mode() == MatchMode.DAILY && match.date().equals(date));
    }

    @Override
    public void delete(String matchId) {
        matches.remove(matchId);
    }
}