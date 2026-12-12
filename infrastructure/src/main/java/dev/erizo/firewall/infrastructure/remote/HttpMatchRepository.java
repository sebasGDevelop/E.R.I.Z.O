package dev.erizo.firewall.infrastructure.remote;

import dev.erizo.firewall.application.MatchRepository;
import dev.erizo.firewall.community.DuplicateDailyMatchException;
import dev.erizo.firewall.community.MatchNotDraftException;
import dev.erizo.firewall.community.MatchRecord;
import dev.erizo.firewall.community.MatchSubmission;
import dev.erizo.firewall.community.UnknownMatchException;
import java.util.Map;
import java.util.Optional;

/** Submits, reads and withdraws matches through the API. */
public final class HttpMatchRepository implements MatchRepository {

    private static final int NOT_FOUND = 404;

    private final ApiClient api;

    public HttpMatchRepository(ApiClient api) {
        this.api = api;
    }

    @Override
    public MatchRecord submit(MatchSubmission submission, Optional<String> idempotencyKey) {
        Map<String, String> headers = idempotencyKey.map(key -> Map.of("Idempotency-Key", key)).orElse(Map.of());
        try {
            return CommunityJson.match(api.post("matches", CommunityJson.submissionBody(submission), headers));
        } catch (ApiProblemException refused) {
            if (refused.is("duplicate-daily-match")) {
                throw new DuplicateDailyMatchException(refused.getMessage());
            }
            throw refused;
        }
    }

    @Override
    public Optional<MatchRecord> find(String matchId) {
        try {
            return Optional.of(CommunityJson.match(api.get("matches/" + ApiClient.encoded(matchId))));
        } catch (ApiProblemException refused) {
            if (refused.status() == NOT_FOUND) {
                return Optional.empty();
            }
            throw refused;
        }
    }

    @Override
    public void deleteDraft(String matchId) {
        try {
            api.delete("matches/" + ApiClient.encoded(matchId));
        } catch (ApiProblemException refused) {
            throw translated(refused, matchId);
        }
    }

    private static RuntimeException translated(ApiProblemException refused, String matchId) {
        if (refused.is("match-not-draft")) {
            return new MatchNotDraftException(refused.getMessage());
        }
        if (refused.status() == NOT_FOUND) {
            return new UnknownMatchException("Unknown match: " + matchId);
        }
        return refused;
    }
}
