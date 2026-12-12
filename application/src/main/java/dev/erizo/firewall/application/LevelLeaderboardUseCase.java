package dev.erizo.firewall.application;

import dev.erizo.firewall.community.LeaderboardPeriod;
import java.util.Optional;

/** Shows a level's weekly leaderboard, with the agent's own entry when they are ranked. */
public final class LevelLeaderboardUseCase {

    private final LeaderboardRepository leaderboards;

    public LevelLeaderboardUseCase(LeaderboardRepository leaderboards) {
        this.leaderboards = leaderboards;
    }

    /** The first page of the level's weekly board as the given agent sees it. */
    public LeaderboardPage weekly(String mapId, String agentId) {
        return leaderboards.page(new LeaderboardQuery(
                LeaderboardPeriod.WEEKLY, mapId, Optional.empty(), Optional.of(agentId), PageQuery.first()));
    }
}
