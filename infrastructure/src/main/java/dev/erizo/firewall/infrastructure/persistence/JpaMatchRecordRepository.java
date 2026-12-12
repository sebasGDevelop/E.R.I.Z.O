package dev.erizo.firewall.infrastructure.persistence;

import dev.erizo.firewall.application.MatchRecordRepository;
import dev.erizo.firewall.community.DuplicateDailyMatchException;
import dev.erizo.firewall.community.MatchMode;
import dev.erizo.firewall.community.MatchRecord;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;

/** Stores matches in the database; its unique daily key refuses a second daily match of an agent and day. */
public final class JpaMatchRecordRepository implements MatchRecordRepository {

    private final MatchRows rows;
    private final JsonColumns json = new JsonColumns();

    JpaMatchRecordRepository(MatchRows rows) {
        this.rows = rows;
    }

    @Override
    public void save(MatchRecord match, Optional<String> idempotencyKey) {
        try {
            rows.saveAndFlush(MatchEntity.from(match, idempotencyKey.orElse(null), json));
        } catch (DataIntegrityViolationException clash) {
            if (breaksDailyKey(clash)) {
                throw new DuplicateDailyMatchException("The agent already played the daily challenge of " + match.date());
            }
            throw clash;
        }
    }

    private static boolean breaksDailyKey(DataIntegrityViolationException clash) {
        String cause = String.valueOf(clash.getMostSpecificCause().getMessage());
        return cause.toLowerCase(Locale.ROOT).contains(MatchEntity.DAILY_KEY_CONSTRAINT);
    }

    @Override
    public Optional<MatchRecord> findById(String matchId) {
        return rows.findById(matchId).map(entity -> entity.toRecord(json));
    }

    @Override
    public Optional<MatchRecord> findByIdempotencyKey(String agentId, String idempotencyKey) {
        return rows.findByAgentIdAndIdempotencyKey(agentId, idempotencyKey).map(entity -> entity.toRecord(json));
    }

    @Override
    public List<MatchRecord> findByAgent(String agentId) {
        return rows.findByAgentIdOrderByPlayedOnAscIdAsc(agentId).stream().map(entity -> entity.toRecord(json)).toList();
    }

    @Override
    public List<MatchRecord> findByMap(String mapId) {
        return rows.findByMapId(mapId).stream().map(entity -> entity.toRecord(json)).toList();
    }

    @Override
    public boolean existsDaily(String agentId, LocalDate date) {
        return rows.existsByAgentIdAndModeAndPlayedOn(agentId, MatchMode.DAILY, date);
    }

    @Override
    public void delete(String matchId) {
        rows.deleteById(matchId);
    }
}