package dev.erizo.firewall.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.erizo.firewall.community.LeaderboardEntry;
import dev.erizo.firewall.community.LeaderboardPeriod;
import dev.erizo.firewall.community.MatchMode;
import dev.erizo.firewall.community.MatchSubmission;
import dev.erizo.firewall.community.RankedEntry;
import dev.erizo.firewall.community.UnknownAgentException;
import dev.erizo.firewall.content.UnknownMapException;
import dev.erizo.firewall.shared.Seed;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class GetLeaderboardPageUseCaseTest {

    private static final String MAP = FakeContent.EASY_MAP;

    private final CommunityTestKit kit = new CommunityTestKit();

    private String agentScoring(String alias, String group, String mapId, long score) {
        String agentId = kit.registerAgent.register(alias, group).id();
        kit.submitMatch.submit(new MatchSubmission(agentId, mapId, new Seed(5), MatchMode.STANDARD, 8, 10, score,
                List.of()), Optional.empty());
        return agentId;
    }

    private LeaderboardPage weekly(Optional<String> group, Optional<String> requester, PageQuery page) {
        return kit.leaderboards.page(new LeaderboardQuery(LeaderboardPeriod.WEEKLY, MAP, group, requester, page));
    }

    private static List<String> aliases(LeaderboardPage page) {
        return page.entries().content().stream().map(ranked -> ranked.entry().agentName()).toList();
    }

    @Test
    void page_ranksPlayersAndTrainingAgentsByScore() {
        kit.trainingAgents.add(LeaderboardEntry.trainingAgent("Agent Spinelock", MAP, 8, 18, 5932));
        agentScoring("Agent Truffle", "potato-patch", MAP, 6000);

        assertThat(aliases(weekly(Optional.empty(), Optional.empty(), PageQuery.first())))
                .containsExactly("Agent Truffle", "Agent Spinelock");
    }

    @Test
    void page_ranksOneMapOnly() {
        agentScoring("Agent Truffle", null, MAP, 6000);
        agentScoring("Agent Yam", null, FakeContent.MEDIUM_MAP, 7000);

        assertThat(aliases(weekly(Optional.empty(), Optional.empty(), PageQuery.first()))).containsExactly("Agent Truffle");
    }

    @Test
    void page_showsTheResultOfEachMatch() {
        agentScoring("Agent Truffle", "potato-patch", MAP, 6000);

        assertThat(weekly(Optional.empty(), Optional.empty(), PageQuery.first()).entries().content().get(0).entry())
                .isEqualTo(LeaderboardEntry.player("Agent Truffle", "potato-patch", MAP, 8, 10, 6000));
    }

    @Test
    void page_group_ranksOnlyThatGroup() {
        agentScoring("Agent Truffle", "potato-patch", MAP, 6000);
        agentScoring("Agent Yam", "root-crew", MAP, 7000);

        assertThat(aliases(weekly(Optional.of("potato-patch"), Optional.empty(), PageQuery.first())))
                .containsExactly("Agent Truffle");
    }

    @Test
    void page_requesterOutsideThePage_getsTheirOwnRank() {
        agentScoring("Agent Yam", null, MAP, 7000);
        agentScoring("Agent Taro", null, MAP, 6500);
        String truffle = agentScoring("Agent Truffle", null, MAP, 6000);

        LeaderboardPage page = weekly(Optional.empty(), Optional.of(truffle), new PageQuery(0, 2));

        assertThat(page.requester()).map(RankedEntry::rank).contains(3);
    }

    @Test
    void page_requesterNotRanked_hasNoOwnEntry() {
        String idle = kit.registerAgent.register("Agent Idle", null).id();

        assertThat(weekly(Optional.empty(), Optional.of(idle), PageQuery.first()).requester()).isEmpty();
    }

    @Test
    void page_unknownRequester_isRejected() {
        assertThatThrownBy(() -> weekly(Optional.empty(), Optional.of("nobody"), PageQuery.first()))
                .isInstanceOf(UnknownAgentException.class);
    }

    @Test
    void page_daily_leavesOutTrainingAgentsAndStandardMatches() {
        kit.trainingAgents.add(LeaderboardEntry.trainingAgent("Agent Spinelock", MAP, 8, 18, 5932));
        agentScoring("Agent Truffle", null, MAP, 6000);

        LeaderboardPage page = kit.leaderboards.page(new LeaderboardQuery(
                LeaderboardPeriod.DAILY, MAP, Optional.empty(), Optional.empty(), PageQuery.first()));

        assertThat(page.entries().content()).isEmpty();
    }

    @Test
    void page_unknownMap_isRejected() {
        LeaderboardQuery query = new LeaderboardQuery(
                LeaderboardPeriod.WEEKLY, "sunflower-field", Optional.empty(), Optional.empty(), PageQuery.first());

        assertThatThrownBy(() -> kit.leaderboards.page(query)).isInstanceOf(UnknownMapException.class);
    }

    @Test
    void query_withoutMap_isRejected() {
        assertThatThrownBy(() -> new LeaderboardQuery(
                LeaderboardPeriod.WEEKLY, " ", Optional.empty(), Optional.empty(), PageQuery.first()))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
