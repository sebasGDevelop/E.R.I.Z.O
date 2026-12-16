package dev.erizo.firewall.client;

import dev.erizo.firewall.application.LeaderboardRepository;
import dev.erizo.firewall.application.LevelLeaderboardUseCase;
import dev.erizo.firewall.application.MatchRepository;
import dev.erizo.firewall.application.RecordFinishedMatchUseCase;
import dev.erizo.firewall.community.AgentProfile;
import dev.erizo.firewall.content.MapSource;
import dev.erizo.firewall.content.WaveSource;
import dev.erizo.firewall.infrastructure.content.BundledTrainingAgents;
import dev.erizo.firewall.infrastructure.content.FallbackContentSource;
import dev.erizo.firewall.infrastructure.content.JsonContentSource;
import dev.erizo.firewall.infrastructure.local.FallbackLeaderboardRepository;
import dev.erizo.firewall.infrastructure.local.FallbackMatchRepository;
import dev.erizo.firewall.infrastructure.local.InMemoryLeaderboardRepository;
import dev.erizo.firewall.infrastructure.local.InMemoryMatchRepository;
import dev.erizo.firewall.infrastructure.remote.ApiClient;
import dev.erizo.firewall.infrastructure.remote.ApiProblemException;
import dev.erizo.firewall.infrastructure.remote.ApiSession;
import dev.erizo.firewall.infrastructure.remote.ApiUnavailableException;
import dev.erizo.firewall.infrastructure.remote.HttpLeaderboardRepository;
import dev.erizo.firewall.infrastructure.remote.HttpMapSource;
import dev.erizo.firewall.infrastructure.remote.HttpMatchRepository;
import dev.erizo.firewall.infrastructure.remote.HttpWaveSource;
import dev.erizo.firewall.infrastructure.remote.TrustStores;
import java.lang.System.Logger.Level;
import java.time.Clock;
import java.util.Optional;
import javax.net.ssl.SSLContext;

/**
 * Builds the content and community adapters the game uses: levels from the API with the bundled ones as
 * fallback, and matches and leaderboards from the API once the agent logs in, or kept on this device otherwise.
 */
public final class CommunityWiring {

    private static final System.Logger LOG = System.getLogger(CommunityWiring.class.getName());
    private static final String LOCAL_PLAYER_ID = "local-player";
    private static final String LOCAL_PLAYER_ALIAS = "You";

    private final FallbackContentSource content;
    private final String agentId;
    private final RecordFinishedMatchUseCase recordMatch;
    private final LevelLeaderboardUseCase leaderboard;

    /** The adapters for the given settings. */
    public CommunityWiring(ApiSettings settings, Clock clock) {
        ApiClient api = new ApiClient(settings.apiUrl(), tls(settings));
        JsonContentSource bundled = new JsonContentSource();
        this.content = new FallbackContentSource(new HttpMapSource(api), new HttpWaveSource(api), bundled, bundled);
        Optional<ApiSession> session = settings.logsIn() ? logIn(api, settings, clock) : Optional.empty();
        this.agentId = session.map(ApiSession::agentId).orElse(LOCAL_PLAYER_ID);
        AgentProfile localPlayer = new AgentProfile(agentId, LOCAL_PLAYER_ALIAS, null, clock.instant());
        InMemoryMatchRepository localMatches = new InMemoryMatchRepository(clock);
        LeaderboardRepository localBoard =
                new InMemoryLeaderboardRepository(localMatches, new BundledTrainingAgents(), localPlayer, clock);
        MatchRepository matches = session
                .<MatchRepository>map(agent -> new FallbackMatchRepository(
                        new HttpMatchRepository(api.withAccessToken(agent::accessToken)), localMatches))
                .orElse(localMatches);
        LeaderboardRepository boards = session.isPresent()
                ? new FallbackLeaderboardRepository(new HttpLeaderboardRepository(api), localBoard)
                : localBoard;
        this.recordMatch = new RecordFinishedMatchUseCase(matches);
        this.leaderboard = new LevelLeaderboardUseCase(boards);
    }

    private static Optional<ApiSession> logIn(ApiClient api, ApiSettings settings, Clock clock) {
        try {
            return Optional.of(ApiSession.login(api, settings.agentAlias().orElseThrow(),
                    settings.agentPassword().orElseThrow(), clock));
        } catch (ApiUnavailableException | ApiProblemException refused) {
            LOG.log(Level.WARNING, "Playing on this device only; the API login failed: {0}", refused.getMessage());
            return Optional.empty();
        }
    }

    private static SSLContext tls(ApiSettings settings) {
        return settings.trustStore()
                .map(store -> TrustStores.trusting(store, settings.trustStorePassword().orElse("").toCharArray()))
                .orElseGet(TrustStores::systemDefault);
    }

    public MapSource maps() {
        return content;
    }

    public WaveSource waves() {
        return content;
    }

    /** The agent the matches and leaderboards are about. */
    public String agentId() {
        return agentId;
    }

    public RecordFinishedMatchUseCase recordMatch() {
        return recordMatch;
    }

    public LevelLeaderboardUseCase leaderboard() {
        return leaderboard;
    }
}
