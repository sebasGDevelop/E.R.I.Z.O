package dev.erizo.firewall.community;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** An agent's profile: active playtime, matches played and won, best score and daily challenge streak. */
public record Profile(long activeMinutes, int matches, int wins, long bestScore, int dailyStreak) {

    /** The profile that an agent's matches and playtime add up to on the given day. */
    public static Profile of(List<MatchRecord> history, PlaytimeTracker playtime, LocalDate today) {
        List<MatchRecord> counted = history.stream().filter(MatchRecord::counts).toList();
        return new Profile(
                playtime.activeMinutes(),
                counted.size(),
                (int) counted.stream().filter(MatchRecord::won).count(),
                counted.stream().mapToLong(MatchRecord::score).max().orElse(0),
                dailyStreak(counted, today));
    }

    private static int dailyStreak(List<MatchRecord> counted, LocalDate today) {
        Set<LocalDate> dailyDates = counted.stream()
                .filter(match -> match.mode() == MatchMode.DAILY)
                .map(MatchRecord::date)
                .collect(Collectors.toSet());
        LocalDate day = dailyDates.contains(today) ? today : today.minusDays(1);
        int streak = 0;
        while (dailyDates.contains(day)) {
            streak++;
            day = day.minusDays(1);
        }
        return streak;
    }
}
