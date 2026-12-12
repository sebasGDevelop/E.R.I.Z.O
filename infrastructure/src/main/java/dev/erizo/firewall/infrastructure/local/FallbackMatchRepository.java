package dev.erizo.firewall.infrastructure.local;

import dev.erizo.firewall.application.MatchRepository;
import dev.erizo.firewall.community.MatchRecord;
import dev.erizo.firewall.community.MatchSubmission;
import dev.erizo.firewall.infrastructure.remote.ApiProblemException;
import dev.erizo.firewall.infrastructure.remote.ApiUnavailableException;
import java.lang.System.Logger.Level;
import java.util.Optional;

/** Sends matches to the API, keeping them on this device whenever the API is unreachable or refuses them. */
public final class FallbackMatchRepository implements MatchRepository {

    private static final System.Logger LOG = System.getLogger(FallbackMatchRepository.class.getName());

    private final MatchRepository remote;
    private final MatchRepository local;

    public FallbackMatchRepository(MatchRepository remote, MatchRepository local) {
        this.remote = remote;
        this.local = local;
    }

    @Override
    public MatchRecord submit(MatchSubmission submission, Optional<String> idempotencyKey) {
        try {
            return remote.submit(submission, idempotencyKey);
        } catch (ApiUnavailableException | ApiProblemException failed) {
            LOG.log(Level.WARNING, "Keeping the match on this device: {0}", failed.getMessage());
            return local.submit(submission, idempotencyKey);
        }
    }

    @Override
    public Optional<MatchRecord> find(String matchId) {
        Optional<MatchRecord> kept = local.find(matchId);
        return kept.isPresent() ? kept : remote.find(matchId);
    }

    @Override
    public void deleteDraft(String matchId) {
        if (local.find(matchId).isPresent()) {
            local.deleteDraft(matchId);
        } else {
            remote.deleteDraft(matchId);
        }
    }
}
