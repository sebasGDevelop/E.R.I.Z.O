package dev.erizo.firewall.community;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.function.BiPredicate;

/** The time window a leaderboard covers, which matches it ranks and whether training agents join it. */
public enum LeaderboardPeriod {
    DAILY(MatchMode.DAILY, false, (date, today) -> date.equals(today)),
    WEEKLY(MatchMode.STANDARD, true,
            (date, today) -> date.with(DayOfWeek.MONDAY).equals(today.with(DayOfWeek.MONDAY))),
    ALL_TIME(MatchMode.STANDARD, true, (date, today) -> true);

    private final MatchMode mode;
    private final boolean trainingAgents;
    private final BiPredicate<LocalDate, LocalDate> window;

    LeaderboardPeriod(MatchMode mode, boolean trainingAgents, BiPredicate<LocalDate, LocalDate> window) {
        this.mode = mode;
        this.trainingAgents = trainingAgents;
        this.window = window;
    }

    /** Whether the match is ranked on this period's board as seen on the given day. */
    public boolean includes(MatchRecord match, LocalDate today) {
        return match.counts() && match.mode() == mode && window.test(match.date(), today);
    }

    /** Whether the level's training agents are ranked on this period's board. */
    public boolean includesTrainingAgents() {
        return trainingAgents;
    }
}
