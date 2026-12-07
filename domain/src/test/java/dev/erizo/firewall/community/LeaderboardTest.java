package dev.erizo.firewall.community;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.groups.Tuple.tuple;

import java.util.List;
import org.junit.jupiter.api.Test;

class LeaderboardTest {

    private static final String MAP = "treehouse-grove";

    private static final Leaderboard BOARD = Leaderboard.forMap(MAP, List.of(
            training("Middle", 4000),
            training("Top", 6000),
            training("Bottom", 1000)));

    private static LeaderboardEntry training(String name, long score) {
        return LeaderboardEntry.trainingAgent(name, MAP, 8, 10, score);
    }

    private static LeaderboardEntry player(String alias, String group, long score) {
        return LeaderboardEntry.player(alias, group, MAP, 8, 12, score);
    }

    private static List<String> names(List<RankedEntry> ranked) {
        return ranked.stream().map(entry -> entry.entry().agentName()).toList();
    }

    @Test
    void ranked_ordersByScoreHighestFirst() {
        assertThat(names(BOARD.ranked())).containsExactly("Top", "Middle", "Bottom");
    }

    @Test
    void ranked_numbersPositionsFromOne() {
        assertThat(BOARD.ranked()).extracting(RankedEntry::rank).containsExactly(1, 2, 3);
    }

    @Test
    void ranked_tiedScoresShareARankAndSkipTheNext() {
        Leaderboard tied = Leaderboard.forMap(MAP, List.of(training("A", 5000), training("B", 5000), training("C", 3000)));

        assertThat(tied.ranked()).extracting(RankedEntry::rank).containsExactly(1, 1, 3);
    }

    @Test
    void ranked_tiedScoresAreOrderedByName() {
        Leaderboard tied = Leaderboard.forMap(MAP, List.of(training("Zed", 5000), training("Amy", 5000)));

        assertThat(names(tied.ranked())).containsExactly("Amy", "Zed");
    }

    @Test
    void ranked_agentWithSeveralMatches_appearsOnceWithTheBestScore() {
        Leaderboard board = Leaderboard.forMap(MAP, List.of(
                player("Agent Truffle", "potato-patch", 3000),
                player("Agent Truffle", "potato-patch", 5200),
                player("Agent Truffle", "potato-patch", 4100)));

        assertThat(board.ranked()).extracting(ranked -> ranked.entry().score()).containsExactly(5200L);
    }

    @Test
    void ranked_playerNamedLikeATrainingAgent_keepsBothEntries() {
        Leaderboard board = Leaderboard.forMap(MAP, List.of(training("Agent Nonce", 4000), player("Agent Nonce", null, 3000)));

        assertThat(board.ranked()).hasSize(2);
    }

    @Test
    void forMap_entryOfAnotherMap_isRejected() {
        LeaderboardEntry elsewhere = LeaderboardEntry.player("Agent Truffle", null, "root-cellar", 8, 12, 5000);

        assertThatThrownBy(() -> Leaderboard.forMap(MAP, List.of(elsewhere)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("root-cellar");
    }

    @Test
    void forMap_keepsTheMapItRanks() {
        assertThat(BOARD.mapId()).isEqualTo(MAP);
    }

    @Test
    void with_placesTheNewEntryByItsScore() {
        Leaderboard grown = BOARD.with(player("You", null, 5000));

        assertThat(names(grown.ranked())).containsExactly("Top", "You", "Middle", "Bottom");
    }

    @Test
    void with_leavesTheOriginalBoardUnchanged() {
        BOARD.with(player("You", null, 5000));

        assertThat(BOARD.ranked()).hasSize(3);
    }

    @Test
    void inGroup_ranksOnlyThatGroupFromOne() {
        Leaderboard board = BOARD.with(player("Agent Yam", "potato-patch", 3500))
                .with(player("Agent Taro", "root-crew", 4500));

        assertThat(board.inGroup("potato-patch").ranked()).extracting(RankedEntry::rank, ranked -> ranked.entry().agentName())
                .containsExactly(tuple(1, "Agent Yam"));
    }

    @Test
    void inGroup_leavesOutTrainingAgents() {
        assertThat(BOARD.inGroup("potato-patch").ranked()).isEmpty();
    }

    @Test
    void rankOf_playerOutsideTheTop_returnsTheirRank() {
        Leaderboard board = BOARD.with(player("Agent Yam", "potato-patch", 500));

        assertThat(board.rankOf("Agent Yam")).map(RankedEntry::rank).contains(4);
    }

    @Test
    void rankOf_trainingAgentName_isNotARealPlayer() {
        assertThat(BOARD.rankOf("Top")).isEmpty();
    }

    @Test
    void top_limitsToTheBestEntries() {
        assertThat(names(BOARD.top(2))).containsExactly("Top", "Middle");
    }

    @Test
    void top_moreThanTheBoardHolds_returnsEveryEntry() {
        assertThat(BOARD.top(10)).hasSize(3);
    }

    @Test
    void entry_withBlankName_isRejected() {
        assertThatThrownBy(() -> player(" ", null, 100)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void entry_withoutMap_isRejected() {
        assertThatThrownBy(() -> LeaderboardEntry.player("You", null, null, 0, 0, 100))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void player_isNotATrainingAgent() {
        assertThat(player("You", null, 100).trainingAgent()).isFalse();
    }

    @Test
    void trainingAgent_belongsToNoGroup() {
        assertThat(training("Top", 100).group()).isNull();
    }
}
