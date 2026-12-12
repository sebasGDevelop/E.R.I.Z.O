package dev.erizo.firewall.infrastructure.local;

import dev.erizo.firewall.application.LeaderboardPage;
import dev.erizo.firewall.application.LeaderboardQuery;
import dev.erizo.firewall.application.LeaderboardRepository;
import dev.erizo.firewall.infrastructure.remote.ApiProblemException;
import dev.erizo.firewall.infrastructure.remote.ApiUnavailableException;
import java.lang.System.Logger.Level;

/** Reads the rankings from the API, or this session's local board when the API is unreachable or refuses. */
public final class FallbackLeaderboardRepository implements LeaderboardRepository {

    private static final System.Logger LOG = System.getLogger(FallbackLeaderboardRepository.class.getName());

    private final LeaderboardRepository remote;
    private final LeaderboardRepository local;

    public FallbackLeaderboardRepository(LeaderboardRepository remote, LeaderboardRepository local) {
        this.remote = remote;
        this.local = local;
    }

    @Override
    public LeaderboardPage page(LeaderboardQuery query) {
        try {
            return remote.page(query);
        } catch (ApiUnavailableException | ApiProblemException failed) {
            LOG.log(Level.WARNING, "Showing the local leaderboard: {0}", failed.getMessage());
            return local.page(query);
        }
    }
}
