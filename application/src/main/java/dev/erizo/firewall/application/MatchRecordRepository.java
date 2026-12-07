package dev.erizo.firewall.application;

import dev.erizo.firewall.community.MatchRecord;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Stores the matches agents submit. */
public interface MatchRecordRepository {

    /** Stores a match under an optional idempotency key, rejecting a second daily match of the same day. */
    void save(MatchRecord match, Optional<String> idempotencyKey);

    /** The match with the given id, if stored. */
    Optional<MatchRecord> findById(String matchId);

    /** The match an agent stored earlier under the given idempotency key, if any. */
    Optional<MatchRecord> findByIdempotencyKey(String agentId, String idempotencyKey);

    /** Every match of the agent. */
    List<MatchRecord> findByAgent(String agentId);

    /** Every match played on the map. */
    List<MatchRecord> findByMap(String mapId);

    /** Whether the agent already submitted a daily challenge match on the given day. */
    boolean existsDaily(String agentId, LocalDate date);

    /** Removes the match with the given id. */
    void delete(String matchId);
}