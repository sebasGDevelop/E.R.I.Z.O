package dev.erizo.firewall.community;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * One level's agents ordered by score, highest first, each agent once with their best entry;
 * equal scores share a rank and the next rank is skipped.
 */
public final class Leaderboard {

    private static final Comparator<LeaderboardEntry> ORDER =
            Comparator.comparingLong(LeaderboardEntry::score).reversed()
                    .thenComparing(LeaderboardEntry::agentName);

    private final String mapId;
    private final List<LeaderboardEntry> entries;

    private Leaderboard(String mapId, List<LeaderboardEntry> entries) {
        if (mapId == null || mapId.isBlank()) {
            throw new IllegalArgumentException("A leaderboard ranks one map; map id is required");
        }
        this.mapId = mapId;
        this.entries = bestPerAgent(requireSameMap(mapId, entries)).stream().sorted(ORDER).toList();
    }

    /** A leaderboard of one map, rejecting entries played on another map. */
    public static Leaderboard forMap(String mapId, List<LeaderboardEntry> entries) {
        return new Leaderboard(mapId, entries);
    }

    /** The map this leaderboard ranks. */
    public String mapId() {
        return mapId;
    }

    /** A new leaderboard that also holds the given entry. */
    public Leaderboard with(LeaderboardEntry entry) {
        List<LeaderboardEntry> grown = new ArrayList<>(entries);
        grown.add(entry);
        return new Leaderboard(mapId, grown);
    }

    /** A new leaderboard ranking only the agents of the given group. */
    public Leaderboard inGroup(String group) {
        return new Leaderboard(mapId, entries.stream().filter(entry -> entry.belongsTo(group)).toList());
    }

    /** Every entry with its rank, best first. */
    public List<RankedEntry> ranked() {
        List<RankedEntry> ranked = new ArrayList<>(entries.size());
        for (int index = 0; index < entries.size(); index++) {
            ranked.add(new RankedEntry(rankAt(index), entries.get(index)));
        }
        return List.copyOf(ranked);
    }

    /** The best entries, at most the given number. */
    public List<RankedEntry> top(int count) {
        List<RankedEntry> ranked = ranked();
        return ranked.subList(0, Math.min(count, ranked.size()));
    }

    /** The ranked entry of the real player with the given alias, if they are on the board. */
    public Optional<RankedEntry> rankOf(String alias) {
        return ranked().stream()
                .filter(ranked -> !ranked.entry().trainingAgent())
                .filter(ranked -> ranked.entry().agentName().equals(alias))
                .findFirst();
    }

    private static List<LeaderboardEntry> requireSameMap(String mapId, List<LeaderboardEntry> entries) {
        entries.stream()
                .filter(entry -> !entry.mapId().equals(mapId))
                .findFirst()
                .ifPresent(stray -> {
                    throw new IllegalArgumentException("Leaderboard of " + mapId + " cannot rank "
                            + stray.agentName() + "'s entry on " + stray.mapId());
                });
        return entries;
    }

    private static List<LeaderboardEntry> bestPerAgent(List<LeaderboardEntry> entries) {
        Map<List<Object>, LeaderboardEntry> best = new LinkedHashMap<>();
        for (LeaderboardEntry entry : entries) {
            best.merge(List.of(entry.agentName(), entry.trainingAgent()), entry,
                    (kept, candidate) -> candidate.score() > kept.score() ? candidate : kept);
        }
        return List.copyOf(best.values());
    }

    private int rankAt(int index) {
        int firstWithSameScore = index;
        while (firstWithSameScore > 0
                && entries.get(firstWithSameScore - 1).score() == entries.get(index).score()) {
            firstWithSameScore--;
        }
        return firstWithSameScore + 1;
    }
}
