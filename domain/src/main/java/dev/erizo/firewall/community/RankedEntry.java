package dev.erizo.firewall.community;

/** A leaderboard entry with its position; tied scores share the same rank. */
public record RankedEntry(int rank, LeaderboardEntry entry) {
}
