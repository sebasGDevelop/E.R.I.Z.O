package dev.erizo.firewall.application;

import dev.erizo.firewall.community.AgentProfile;
import dev.erizo.firewall.community.Leaderboard;
import dev.erizo.firewall.community.LeaderboardEntry;
import dev.erizo.firewall.community.MatchRecord;
import dev.erizo.firewall.community.RankedEntry;
import dev.erizo.firewall.content.MapSource;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Ranks one level for a period, optionally within a group, and finds the asking agent on it. */
public final class GetLeaderboardPageUseCase {

    private final MatchRecordRepository matches;
    private final AgentProfileRepository agents;
    private final TrainingAgentRepository trainingAgents;
    private final GetProfileUseCase profiles;
    private final MapSource maps;
    private final Clock clock;

    public GetLeaderboardPageUseCase(MatchRecordRepository matches, AgentProfileRepository agents,
            TrainingAgentRepository trainingAgents, GetProfileUseCase profiles, MapSource maps, Clock clock) {
        this.matches = matches;
        this.agents = agents;
        this.trainingAgents = trainingAgents;
        this.profiles = profiles;
        this.maps = maps;
        this.clock = clock;
    }

    /** The requested page of the board, rejecting an unknown level or asking agent. */
    public LeaderboardPage page(LeaderboardQuery query) {
        String mapId = maps.map(query.mapId()).id();
        Leaderboard board = Leaderboard.forMap(mapId, entries(query, mapId));
        Leaderboard ranked = query.group().map(board::inGroup).orElse(board);
        Optional<RankedEntry> requester = query.requesterId()
                .map(profiles::agent)
                .flatMap(agent -> ranked.rankOf(agent.alias()));
        return new LeaderboardPage(Page.of(ranked.ranked(), query.page()), requester);
    }

    private List<LeaderboardEntry> entries(LeaderboardQuery query, String mapId) {
        LocalDate today = LocalDate.now(clock);
        List<MatchRecord> ranked = matches.findByMap(mapId).stream()
                .filter(match -> query.period().includes(match, today))
                .toList();
        Map<String, AgentProfile> players = agents.findAllById(ranked.stream().map(MatchRecord::agentId).toList())
                .stream().collect(Collectors.toMap(AgentProfile::id, Function.identity()));
        List<LeaderboardEntry> entries = new ArrayList<>();
        ranked.stream()
                .filter(match -> players.containsKey(match.agentId()))
                .map(match -> playerEntry(match, players.get(match.agentId())))
                .forEach(entries::add);
        if (query.period().includesTrainingAgents()) {
            entries.addAll(trainingAgents.findByMap(mapId));
        }
        return entries;
    }

    private static LeaderboardEntry playerEntry(MatchRecord match, AgentProfile agent) {
        return LeaderboardEntry.player(agent.alias(), agent.group(), match.mapId(),
                match.wavesCleared(), match.nodeIntegrity(), match.score());
    }
}
