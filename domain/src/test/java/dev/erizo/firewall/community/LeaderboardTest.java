package dev.erizo.firewall.community;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;

class LeaderboardTest {

    private static final Leaderboard BOARD = Leaderboard.of(List.of(
            LeaderboardEntry.trainingAgent("Middle", 4000),
            LeaderboardEntry.trainingAgent("Top", 6000),
            LeaderboardEntry.trainingAgent("Bottom", 1000)));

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
        Leaderboard tied = Leaderboard.of(List.of(
                LeaderboardEntry.trainingAgent("A", 5000),
                LeaderboardEntry.trainingAgent("B", 5000),
                LeaderboardEntry.trainingAgent("C", 3000)));

        assertThat(tied.ranked()).extracting(RankedEntry::rank).containsExactly(1, 1, 3);
    }

    @Test
    void ranked_tiedScoresAreOrderedByName() {
        Leaderboard tied = Leaderboard.of(List.of(
                LeaderboardEntry.trainingAgent("Zed", 5000),
                LeaderboardEntry.trainingAgent("Amy", 5000)));

        assertThat(names(tied.ranked())).containsExactly("Amy", "Zed");
    }

    @Test
    void with_placesTheNewEntryByItsScore() {
        Leaderboard grown = BOARD.with(LeaderboardEntry.player("You", 5000));

        assertThat(names(grown.ranked())).containsExactly("Top", "You", "Middle", "Bottom");
    }

    @Test
    void with_leavesTheOriginalBoardUnchanged() {
        BOARD.with(LeaderboardEntry.player("You", 5000));

        assertThat(BOARD.ranked()).hasSize(3);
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
        assertThatThrownBy(() -> LeaderboardEntry.player(" ", 100))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void player_isNotATrainingAgent() {
        assertThat(LeaderboardEntry.player("You", 100).trainingAgent()).isFalse();
    }
}
