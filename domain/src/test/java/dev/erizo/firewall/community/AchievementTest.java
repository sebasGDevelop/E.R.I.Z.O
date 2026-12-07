package dev.erizo.firewall.community;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class AchievementTest {

    @Test
    void isEarnedBy_firstSprout_needsOneMatch() {
        assertThat(Achievement.FIRST_SPROUT.isEarnedBy(new Profile(0, 1, 0, 0, 0))).isTrue();
    }

    @Test
    void isEarnedBy_fullHarvest_needsAWin() {
        assertThat(Achievement.FULL_HARVEST.isEarnedBy(new Profile(0, 3, 0, 2400, 0))).isFalse();
    }

    @Test
    void isEarnedBy_threeDayStreak_needsThreeDays() {
        assertThat(Achievement.THREE_DAY_STREAK.isEarnedBy(new Profile(0, 3, 3, 4000, 3))).isTrue();
    }

    @Test
    void isEarnedBy_hourInTheField_needsSixtyMinutes() {
        assertThat(Achievement.HOUR_IN_THE_FIELD.isEarnedBy(new Profile(59, 9, 4, 4000, 0))).isFalse();
    }

    @Test
    void isEarnedBy_greenThumb_needsFiveThousandPoints() {
        assertThat(Achievement.GREEN_THUMB.isEarnedBy(new Profile(0, 1, 1, 5000, 0))).isTrue();
    }

    @Test
    void fromId_findsTheAchievement() {
        assertThat(Achievement.fromId("daily-gardener")).contains(Achievement.DAILY_GARDENER);
    }

    @Test
    void fromId_unknownId_isEmpty() {
        assertThat(Achievement.fromId("golden-carrot")).isEmpty();
    }
}
