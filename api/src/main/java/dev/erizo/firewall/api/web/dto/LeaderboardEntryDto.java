package dev.erizo.firewall.api.web.dto;

import dev.erizo.firewall.community.LeaderboardEntry;
import dev.erizo.firewall.community.RankedEntry;

/** One ranked row of a leaderboard: alias and group, never a real name. */
public record LeaderboardEntryDto(
        int rank,
        String alias,
        String group,
        String mapId,
        int wavesCleared,
        int nodeIntegrity,
        long score,
        boolean trainingAgent) {

    /** The ranked entry's public fields. */
    public static LeaderboardEntryDto from(RankedEntry ranked) {
        LeaderboardEntry entry = ranked.entry();
        return new LeaderboardEntryDto(ranked.rank(), entry.agentName(), entry.group(), entry.mapId(),
                entry.wavesCleared(), entry.nodeIntegrity(), entry.score(), entry.trainingAgent());
    }
}