package dev.erizo.firewall.application;

import dev.erizo.firewall.community.LeaderboardPeriod;
import java.util.Optional;

/** Which board to read: its period and level, an optional group, the agent asking and the page. */
public record LeaderboardQuery(
        LeaderboardPeriod period,
        String mapId,
        Optional<String> group,
        Optional<String> requesterId,
        PageQuery page) {

    public LeaderboardQuery {
        if (period == null) {
            throw new IllegalArgumentException("Board is required");
        }
        if (mapId == null || mapId.isBlank()) {
            throw new IllegalArgumentException("Map is required: a leaderboard ranks one level at a time");
        }
        group = group.filter(name -> !name.isBlank());
        requesterId = requesterId.filter(id -> !id.isBlank());
    }
}
