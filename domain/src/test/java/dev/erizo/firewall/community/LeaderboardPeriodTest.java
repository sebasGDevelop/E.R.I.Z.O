package dev.erizo.firewall.community;

import static dev.erizo.firewall.community.CommunityFixtures.TODAY;
import static dev.erizo.firewall.community.CommunityFixtures.match;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class LeaderboardPeriodTest {

    private static final LocalDate MONDAY = LocalDate.parse("2026-12-07");
    private static final LocalDate SUNDAY_BEFORE = LocalDate.parse("2026-12-06");

    @Test
    void daily_includesTodaysDailyMatch() {
        assertThat(LeaderboardPeriod.DAILY.includes(match(MatchMode.DAILY, TODAY, 10, 4000), TODAY)).isTrue();
    }

    @Test
    void daily_leavesOutYesterdaysDailyMatch() {
        assertThat(LeaderboardPeriod.DAILY.includes(match(MatchMode.DAILY, TODAY.minusDays(1), 10, 4000), TODAY)).isFalse();
    }

    @Test
    void daily_leavesOutStandardMatches() {
        assertThat(LeaderboardPeriod.DAILY.includes(match(MatchMode.STANDARD, TODAY, 10, 4000), TODAY)).isFalse();
    }

    @Test
    void weekly_includesAStandardMatchFromMondayOfTheSameWeek() {
        assertThat(LeaderboardPeriod.WEEKLY.includes(match(MatchMode.STANDARD, MONDAY, 10, 4000), TODAY)).isTrue();
    }

    @Test
    void weekly_leavesOutTheSundayBefore() {
        assertThat(LeaderboardPeriod.WEEKLY.includes(match(MatchMode.STANDARD, SUNDAY_BEFORE, 10, 4000), TODAY)).isFalse();
    }

    @Test
    void weekly_leavesOutDailyMatches() {
        assertThat(LeaderboardPeriod.WEEKLY.includes(match(MatchMode.DAILY, TODAY, 10, 4000), TODAY)).isFalse();
    }

    @Test
    void allTime_includesAnOldStandardMatch() {
        assertThat(LeaderboardPeriod.ALL_TIME.includes(match(MatchMode.STANDARD, TODAY.minusYears(1), 10, 4000), TODAY))
                .isTrue();
    }

    @Test
    void allTime_leavesOutARejectedMatch() {
        MatchRecord rejected = match(MatchMode.STANDARD, TODAY, 10, 4000, MatchStatus.REJECTED);

        assertThat(LeaderboardPeriod.ALL_TIME.includes(rejected, TODAY)).isFalse();
    }

    @Test
    void includesTrainingAgents_onlyOnWeeklyAndAllTime() {
        assertThat(LeaderboardPeriod.values()).filteredOn(LeaderboardPeriod::includesTrainingAgents)
                .containsExactly(LeaderboardPeriod.WEEKLY, LeaderboardPeriod.ALL_TIME);
    }
}
