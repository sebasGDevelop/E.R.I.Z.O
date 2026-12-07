package dev.erizo.firewall.community;

import static dev.erizo.firewall.community.CommunityFixtures.TODAY;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class DailyChallengeProviderTest {

    private static final List<String> MAPS = List.of("treehouse-grove", "root-cellar", "canopy-uplink");

    private final DailyChallengeProvider provider = new DailyChallengeProvider("test-secret");

    @Test
    void challengeFor_sameDay_isTheSameForEveryone() {
        assertThat(provider.challengeFor(TODAY, MAPS)).isEqualTo(new DailyChallengeProvider("test-secret").challengeFor(TODAY, MAPS));
    }

    @Test
    void challengeFor_mapOrder_doesNotMatter() {
        List<String> reversed = List.of("canopy-uplink", "root-cellar", "treehouse-grove");

        assertThat(provider.challengeFor(TODAY, reversed)).isEqualTo(provider.challengeFor(TODAY, MAPS));
    }

    @Test
    void challengeFor_nextDay_hasAnotherSeed() {
        assertThat(provider.challengeFor(TODAY.plusDays(1), MAPS).seed()).isNotEqualTo(provider.challengeFor(TODAY, MAPS).seed());
    }

    @Test
    void challengeFor_anotherSecret_hasAnotherSeed() {
        DailyChallengeProvider other = new DailyChallengeProvider("other-secret");

        assertThat(other.challengeFor(TODAY, MAPS).seed()).isNotEqualTo(provider.challengeFor(TODAY, MAPS).seed());
    }

    @Test
    void challengeFor_seedFitsAJsonNumberExactly() {
        assertThat(IntStream.range(0, 60).mapToLong(day -> provider.challengeFor(TODAY.plusDays(day), MAPS).seed().value()))
                .allMatch(seed -> seed >= 0 && seed <= (1L << 53) - 1);
    }

    @Test
    void challengeFor_overTwoMonths_usesEveryMap() {
        assertThat(IntStream.range(0, 60).mapToObj(day -> provider.challengeFor(TODAY.plusDays(day), MAPS).mapId()).distinct())
                .containsExactlyInAnyOrderElementsOf(MAPS);
    }

    @Test
    void challengeFor_keepsTheDate() {
        assertThat(provider.challengeFor(TODAY, MAPS).date()).isEqualTo(TODAY);
    }

    @Test
    void challengeFor_noMaps_isRejected() {
        assertThatThrownBy(() -> provider.challengeFor(TODAY, List.of())).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void new_blankSecret_isRejected() {
        assertThatThrownBy(() -> new DailyChallengeProvider(" ")).isInstanceOf(IllegalArgumentException.class);
    }
}
