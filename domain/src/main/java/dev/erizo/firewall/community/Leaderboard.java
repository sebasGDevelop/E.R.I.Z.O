package dev.erizo.firewall.community;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Agents ordered by score, highest first; equal scores share a rank and the next rank is skipped. */
public final class Leaderboard {

    private static final Comparator<LeaderboardEntry> ORDER =
            Comparator.comparingLong(LeaderboardEntry::score).reversed()
                    .thenComparing(LeaderboardEntry::agentName);

    private final List<LeaderboardEntry> entries;

    private Leaderboard(List<LeaderboardEntry> entries) {
        this.entries = entries.stream().sorted(ORDER).toList();
    }

    /** A leaderboard holding the given entries. */
    public static Leaderboard of(List<LeaderboardEntry> entries) {
        return new Leaderboard(entries);
    }

    /** A new leaderboard that also holds the given entry. */
    public Leaderboard with(LeaderboardEntry entry) {
        List<LeaderboardEntry> grown = new ArrayList<>(entries);
        grown.add(entry);
        return new Leaderboard(grown);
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

    private int rankAt(int index) {
        int firstWithSameScore = index;
        while (firstWithSameScore > 0
                && entries.get(firstWithSameScore - 1).score() == entries.get(index).score()) {
            firstWithSameScore--;
        }
        return firstWithSameScore + 1;
    }
}
