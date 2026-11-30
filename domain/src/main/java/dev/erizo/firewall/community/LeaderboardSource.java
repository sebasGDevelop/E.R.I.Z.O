package dev.erizo.firewall.community;

/** Supplies the weekly leaderboard. */
public interface LeaderboardSource {

    /** The current week's leaderboard. */
    Leaderboard weekly();
}
