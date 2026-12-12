package dev.erizo.firewall.application;

import dev.erizo.firewall.community.MatchRecord;
import dev.erizo.firewall.community.MatchSubmission;
import java.util.Optional;

/** Where the game sends its finished matches and reads them back. */
public interface MatchRepository {

    /** Submits a finished match once per idempotency key and returns it as stored. */
    MatchRecord submit(MatchSubmission submission, Optional<String> idempotencyKey);

    /** The match with the given id, if it exists. */
    Optional<MatchRecord> find(String matchId);

    /** Withdraws a match that is still pending validation. */
    void deleteDraft(String matchId);
}
