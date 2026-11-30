package dev.erizo.firewall.community;

/** One agent's best score on a leaderboard; training agents are built-in rivals, not real players. */
public record LeaderboardEntry(String agentName, long score, boolean trainingAgent) {

    public LeaderboardEntry {
        if (agentName == null || agentName.isBlank()) {
            throw new IllegalArgumentException("Agent name is required");
        }
    }

    /** A real player's entry. */
    public static LeaderboardEntry player(String agentName, long score) {
        return new LeaderboardEntry(agentName, score, false);
    }

    /** A built-in training agent's entry. */
    public static LeaderboardEntry trainingAgent(String agentName, long score) {
        return new LeaderboardEntry(agentName, score, true);
    }
}
