package dev.erizo.firewall.community;

/** One agent's result on a level's leaderboard; training agents are built-in rivals, not real players. */
public record LeaderboardEntry(
        String agentName,
        String group,
        String mapId,
        int wavesCleared,
        int nodeIntegrity,
        long score,
        boolean trainingAgent) {

    public LeaderboardEntry {
        if (agentName == null || agentName.isBlank()) {
            throw new IllegalArgumentException("Agent name is required");
        }
        if (mapId == null || mapId.isBlank()) {
            throw new IllegalArgumentException("Leaderboard entry of " + agentName + ": map id is required");
        }
        group = group == null || group.isBlank() ? null : group;
    }

    /** A real player's entry, shown by alias and group. */
    public static LeaderboardEntry player(
            String alias, String group, String mapId, int wavesCleared, int nodeIntegrity, long score) {
        return new LeaderboardEntry(alias, group, mapId, wavesCleared, nodeIntegrity, score, false);
    }

    /** A built-in training agent's entry; training agents belong to no group. */
    public static LeaderboardEntry trainingAgent(
            String agentName, String mapId, int wavesCleared, int nodeIntegrity, long score) {
        return new LeaderboardEntry(agentName, null, mapId, wavesCleared, nodeIntegrity, score, true);
    }

    /** Whether the entry belongs to the given group. */
    public boolean belongsTo(String groupName) {
        return group != null && group.equals(groupName);
    }
}
