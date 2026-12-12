package dev.erizo.firewall.application;

/** Where the game reads the rankings of a level. */
public interface LeaderboardRepository {

    /** One page of the requested board, with the asking agent's own entry when they are ranked. */
    LeaderboardPage page(LeaderboardQuery query);
}
