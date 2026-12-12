package dev.erizo.firewall.application;

import static org.assertj.core.api.Assertions.assertThat;

import dev.erizo.firewall.community.LeaderboardPeriod;
import dev.erizo.firewall.community.MatchMode;
import dev.erizo.firewall.community.MatchRecord;
import dev.erizo.firewall.community.MatchStatus;
import dev.erizo.firewall.community.MatchSubmission;
import dev.erizo.firewall.community.RecordedCommand;
import dev.erizo.firewall.defense.MatchResult;
import dev.erizo.firewall.shared.Seed;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class ClientCommunityUseCaseTest {

    private final List<MatchSubmission> submitted = new ArrayList<>();
    private final List<Optional<String>> keys = new ArrayList<>();
    private final List<LeaderboardQuery> queries = new ArrayList<>();

    private final MatchRepository matches = new MatchRepository() {
        @Override
        public MatchRecord submit(MatchSubmission submission, Optional<String> idempotencyKey) {
            submitted.add(submission);
            keys.add(idempotencyKey);
            return new MatchRecord("match-1", submission.agentId(), submission.mapId(), submission.seed(),
                    submission.mode(), LocalDate.parse("2026-12-09"), submission.wavesCleared(),
                    submission.nodeIntegrity(), submission.clientScore(), MatchStatus.PENDING_VALIDATION,
                    submission.commands());
        }

        @Override
        public Optional<MatchRecord> find(String matchId) {
            return Optional.empty();
        }

        @Override
        public void deleteDraft(String matchId) {
        }
    };

    private final LeaderboardRepository boards = query -> {
        queries.add(query);
        return new LeaderboardPage(new Page<>(List.of(), 0, 20, 0), Optional.empty());
    };

    private void recordAWin() {
        new RecordFinishedMatchUseCase(matches).record("agent-1", "root-cellar", new MatchResult(8, 14, 37, 5437),
                List.of(RecordedCommand.callWave(4)), "key-1");
    }

    @Test
    void record_submitsTheResultAsAStandardMatch() {
        recordAWin();

        assertThat(submitted.get(0)).isEqualTo(new MatchSubmission("agent-1", "root-cellar", new Seed(0),
                MatchMode.STANDARD, 8, 14, 5437, List.of(RecordedCommand.callWave(4))));
    }

    @Test
    void record_passesTheIdempotencyKey() {
        recordAWin();

        assertThat(keys).containsExactly(Optional.of("key-1"));
    }

    @Test
    void weekly_asksForTheLevelsWeeklyBoardAsTheAgentSeesIt() {
        new LevelLeaderboardUseCase(boards).weekly("root-cellar", "agent-1");

        assertThat(queries).containsExactly(new LeaderboardQuery(LeaderboardPeriod.WEEKLY, "root-cellar",
                Optional.empty(), Optional.of("agent-1"), PageQuery.first()));
    }
}
