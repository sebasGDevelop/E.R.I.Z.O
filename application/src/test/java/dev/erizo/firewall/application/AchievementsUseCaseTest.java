package dev.erizo.firewall.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.erizo.firewall.community.Achievement;
import dev.erizo.firewall.community.MatchMode;
import dev.erizo.firewall.community.MatchSubmission;
import dev.erizo.firewall.community.UnknownAgentException;
import dev.erizo.firewall.community.UnlockedAchievement;
import dev.erizo.firewall.shared.Seed;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class AchievementsUseCaseTest {

    private final CommunityTestKit kit = new CommunityTestKit();
    private final String agentId = kit.registerAgent.register("Agent Truffle", null).id();

    private void playALostMatch() {
        kit.submitMatch.submit(new MatchSubmission(agentId, FakeContent.EASY_MAP, new Seed(3), MatchMode.STANDARD,
                4, 0, 2300, List.of()), Optional.empty());
    }

    @Test
    void catalog_listsEveryAchievement() {
        assertThat(kit.achievements.catalog(PageQuery.first()).totalElements()).isEqualTo(Achievement.values().length);
    }

    @Test
    void unlockedBy_newAgent_hasNone() {
        assertThat(kit.achievements.unlockedBy(agentId, PageQuery.first()).content()).isEmpty();
    }

    @Test
    void unlockedBy_unknownAgent_isRejected() {
        assertThatThrownBy(() -> kit.achievements.unlockedBy("nobody", PageQuery.first()))
                .isInstanceOf(UnknownAgentException.class);
    }

    @Test
    void unlockEarned_afterTheFirstMatch_unlocksFirstSprout() {
        playALostMatch();

        assertThat(kit.achievements.unlockedBy(agentId, PageQuery.first()).content())
                .extracting(UnlockedAchievement::achievement).containsExactly(Achievement.FIRST_SPROUT);
    }

    @Test
    void unlockEarned_secondTime_unlocksNothingNew() {
        playALostMatch();

        assertThat(kit.achievements.unlockEarned(agentId)).isEmpty();
    }

    @Test
    void unlockEarned_stampsTheCurrentTime() {
        playALostMatch();

        assertThat(kit.unlocked.findByAgent(agentId).get(0).unlockedAt()).isEqualTo(CommunityTestKit.NOW);
    }
}
