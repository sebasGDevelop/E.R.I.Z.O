package dev.erizo.firewall.application;

import dev.erizo.firewall.community.Leaderboard;
import dev.erizo.firewall.community.LeaderboardEntry;
import dev.erizo.firewall.community.LeaderboardSource;
import java.util.Optional;

/** Shows the weekly leaderboard, placing the player's latest score on it when there is one. */
public final class WeeklyLeaderboardUseCase {

    private final LeaderboardSource source;

    public WeeklyLeaderboardUseCase(LeaderboardSource source) {
        this.source = source;
    }

    /** The weekly board, with the player's entry ranked among the others when present. */
    public Leaderboard show(Optional<LeaderboardEntry> player) {
        Leaderboard weekly = source.weekly();
        return player.map(weekly::with).orElse(weekly);
    }
}
