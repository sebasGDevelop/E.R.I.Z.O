package dev.erizo.firewall.application;

import static org.assertj.core.api.Assertions.assertThat;

import dev.erizo.firewall.community.Leaderboard;
import dev.erizo.firewall.community.LeaderboardEntry;
import dev.erizo.firewall.community.RankedEntry;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class WeeklyLeaderboardUseCaseTest {

    private static final String MAP = "treehouse-grove";


    private final WeeklyLeaderboardUseCase useCase = new WeeklyLeaderboardUseCase(() -> Leaderboard.forMap(MAP, List.of(
            LeaderboardEntry.trainingAgent("Agent Top", MAP, 8, 18, 6000),
            LeaderboardEntry.trainingAgent("Agent Low", MAP, 2, 0, 1000))));

    private static List<String> names(Leaderboard board) {
        return board.ranked().stream().map(RankedEntry::entry).map(LeaderboardEntry::agentName).toList();
    }

    @Test
    void show_withoutAPlayerScore_listsTheWeeklyBoard() {
        assertThat(names(useCase.show(Optional.empty()))).containsExactly("Agent Top", "Agent Low");
    }

    @Test
    void show_withAPlayerScore_ranksThePlayerAmongTheOthers() {
        Leaderboard board = useCase.show(Optional.of(LeaderboardEntry.player("You", null, MAP, 7, 0, 3500)));

        assertThat(names(board)).containsExactly("Agent Top", "You", "Agent Low");
    }
}
