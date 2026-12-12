package dev.erizo.firewall.infrastructure.local;

import dev.erizo.firewall.application.LeaderboardPage;
import dev.erizo.firewall.application.LeaderboardQuery;
import dev.erizo.firewall.application.LeaderboardRepository;
import dev.erizo.firewall.application.Page;
import dev.erizo.firewall.application.TrainingAgentRepository;
import dev.erizo.firewall.community.AgentProfile;
import dev.erizo.firewall.community.Leaderboard;
import dev.erizo.firewall.community.LeaderboardEntry;
import dev.erizo.firewall.community.MatchRecord;
import dev.erizo.firewall.community.RankedEntry;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Ranks the local player's matches of this session against the level's bundled training agents. */
public final class InMemoryLeaderboardRepository implements LeaderboardRepository {

    private final InMemoryMatchRepository matches;
    private final TrainingAgentRepository trainingAgents;
    private final AgentProfile player;
    private final Clock clock;

    public InMemoryLeaderboardRepository(InMemoryMatchRepository matches, TrainingAgentRepository trainingAgents,
            AgentProfile player, Clock clock) {
        this.matches = matches;
        this.trainingAgents = trainingAgents;
        this.player = player;
        this.clock = clock;
    }

    @Override
    public LeaderboardPage page(LeaderboardQuery query) {
        Leaderboard board = Leaderboard.forMap(query.mapId(), entries(query));
        Leaderboard ranked = query.group().map(board::inGroup).orElse(board);
        Optional<RankedEntry> requester = query.requesterId()
                .filter(player.id()::equals)
                .flatMap(id -> ranked.rankOf(player.alias()));
        return new LeaderboardPage(Page.of(ranked.ranked(), query.page()), requester);
    }

    private List<LeaderboardEntry> entries(LeaderboardQuery query) {
        LocalDate today = LocalDate.now(clock);
        List<LeaderboardEntry> entries = new ArrayList<>();
        matches.byAgent(player.id()).stream()
                .filter(match -> match.mapId().equals(query.mapId()))
                .filter(match -> query.period().includes(match, today))
                .map(this::playerEntry)
                .forEach(entries::add);
        if (query.period().includesTrainingAgents()) {
            entries.addAll(trainingAgents.findByMap(query.mapId()));
        }
        return entries;
    }

    private LeaderboardEntry playerEntry(MatchRecord match) {
        return LeaderboardEntry.player(player.alias(), player.group(), match.mapId(), match.wavesCleared(),
                match.nodeIntegrity(), match.score());
    }
}
