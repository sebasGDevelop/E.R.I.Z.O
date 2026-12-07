package dev.erizo.firewall.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.erizo.firewall.community.DailyChallengeNotPublishedException;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class GetDailyChallengeUseCaseTest {

    private static final LocalDate TODAY = LocalDate.ofInstant(CommunityTestKit.NOW, ZoneOffset.UTC);

    private final GetDailyChallengeUseCase daily = new CommunityTestKit().dailyChallenges;

    @Test
    void today_isTheChallengeOfTheCurrentDate() {
        assertThat(daily.today()).isEqualTo(daily.challengeFor(TODAY));
    }

    @Test
    void challengeFor_pastDay_isServed() {
        assertThat(daily.challengeFor(TODAY.minusDays(30)).date()).isEqualTo(TODAY.minusDays(30));
    }

    @Test
    void challengeFor_playsOneOfTheLevels() {
        assertThat(daily.challengeFor(TODAY).mapId()).isIn(FakeContent.EASY_MAP, FakeContent.MEDIUM_MAP);
    }

    @Test
    void challengeFor_tomorrow_isNotPublishedYet() {
        assertThatThrownBy(() -> daily.challengeFor(TODAY.plusDays(1)))
                .isInstanceOf(DailyChallengeNotPublishedException.class);
    }
}
