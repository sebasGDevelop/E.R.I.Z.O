package dev.erizo.firewall.community;

import static dev.erizo.firewall.community.CommunityFixtures.TODAY;
import static dev.erizo.firewall.community.CommunityFixtures.match;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class ProfileTest {

    private static final PlaytimeTracker IDLE = PlaytimeTracker.start("agent-1");

    @Test
    void of_noMatches_isEmpty() {
        assertThat(Profile.of(List.of(), IDLE, TODAY)).isEqualTo(new Profile(0, 0, 0, 0, 0));
    }

    @Test
    void of_countsEveryMatchThatIsNotRejected() {
        List<MatchRecord> history = List.of(
                match(MatchMode.STANDARD, TODAY, 10, 4000),
                match(MatchMode.STANDARD, TODAY, 0, 2500),
                match(MatchMode.STANDARD, TODAY, 20, 9000, MatchStatus.REJECTED));

        assertThat(Profile.of(history, IDLE, TODAY).matches()).isEqualTo(2);
    }

    @Test
    void of_countsAWinWhenTheNodeStillStands() {
        List<MatchRecord> history = List.of(match(MatchMode.STANDARD, TODAY, 10, 4000), match(MatchMode.STANDARD, TODAY, 0, 2500));

        assertThat(Profile.of(history, IDLE, TODAY).wins()).isEqualTo(1);
    }

    @Test
    void of_keepsTheBestScore() {
        List<MatchRecord> history = List.of(match(MatchMode.STANDARD, TODAY, 10, 4000), match(MatchMode.STANDARD, TODAY, 12, 5100));

        assertThat(Profile.of(history, IDLE, TODAY).bestScore()).isEqualTo(5100);
    }

    @Test
    void of_takesTheActiveMinutesFromThePlaytime() {
        PlaytimeTracker playtime = new PlaytimeTracker("agent-1", 600, null);

        assertThat(Profile.of(List.of(), playtime, TODAY).activeMinutes()).isEqualTo(10);
    }

    @Test
    void of_dailyMatchesOnConsecutiveDaysEndingToday_countTheStreak() {
        List<MatchRecord> history = List.of(
                match(MatchMode.DAILY, TODAY, 10, 4000),
                match(MatchMode.DAILY, TODAY.minusDays(1), 10, 4001),
                match(MatchMode.DAILY, TODAY.minusDays(2), 10, 4002),
                match(MatchMode.DAILY, TODAY.minusDays(4), 10, 4003));

        assertThat(Profile.of(history, IDLE, TODAY).dailyStreak()).isEqualTo(3);
    }

    @Test
    void of_streakEndingYesterday_stillCounts() {
        List<MatchRecord> history = List.of(match(MatchMode.DAILY, TODAY.minusDays(1), 10, 4000));

        assertThat(Profile.of(history, IDLE, TODAY).dailyStreak()).isEqualTo(1);
    }

    @Test
    void of_lastDailyTwoDaysAgo_hasNoStreak() {
        List<MatchRecord> history = List.of(match(MatchMode.DAILY, TODAY.minusDays(2), 10, 4000));

        assertThat(Profile.of(history, IDLE, TODAY).dailyStreak()).isZero();
    }

    @Test
    void of_standardMatches_doNotCountForTheStreak() {
        List<MatchRecord> history = List.of(match(MatchMode.STANDARD, TODAY, 10, 4000));

        assertThat(Profile.of(history, IDLE, TODAY).dailyStreak()).isZero();
    }
}
