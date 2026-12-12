package dev.erizo.firewall.infrastructure.local;

import static org.assertj.core.api.Assertions.assertThat;

import dev.erizo.firewall.application.LeaderboardPage;
import dev.erizo.firewall.application.LeaderboardQuery;
import dev.erizo.firewall.application.LeaderboardRepository;
import dev.erizo.firewall.application.MatchRepository;
import dev.erizo.firewall.application.Page;
import dev.erizo.firewall.application.PageQuery;
import dev.erizo.firewall.community.LeaderboardPeriod;
import dev.erizo.firewall.community.MatchMode;
import dev.erizo.firewall.community.MatchRecord;
import dev.erizo.firewall.community.MatchSubmission;
import dev.erizo.firewall.infrastructure.remote.ApiProblemException;
import dev.erizo.firewall.infrastructure.remote.ApiUnavailableException;
import dev.erizo.firewall.shared.Seed;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class FallbackRepositoriesTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-09T10:00:00Z"), ZoneOffset.UTC);
    private static final MatchSubmission SUBMISSION =
            new MatchSubmission("agent-1", "root-cellar", new Seed(0), MatchMode.STANDARD, 8, 9, 5300, List.of());
    private static final LeaderboardQuery QUERY = new LeaderboardQuery(
            LeaderboardPeriod.WEEKLY, "root-cellar", Optional.empty(), Optional.of("agent-1"), PageQuery.first());

    private final InMemoryMatchRepository local = new InMemoryMatchRepository(CLOCK);

    private static MatchRepository remoteFailingWith(RuntimeException failure) {
        return new MatchRepository() {
            @Override
            public MatchRecord submit(MatchSubmission submission, Optional<String> idempotencyKey) {
                throw failure;
            }

            @Override
            public Optional<MatchRecord> find(String matchId) {
                throw failure;
            }

            @Override
            public void deleteDraft(String matchId) {
                throw failure;
            }
        };
    }

    private static LeaderboardPage pageOf(long totalElements) {
        return new LeaderboardPage(new Page<>(List.of(), 0, 20, totalElements), Optional.empty());
    }

    @Test
    void submit_apiUnreachable_keepsTheMatchOnThisDevice() {
        MatchRepository matches = new FallbackMatchRepository(
                remoteFailingWith(new ApiUnavailableException("down")), local);

        MatchRecord kept = matches.submit(SUBMISSION, Optional.of("key-1"));

        assertThat(local.find(kept.id())).contains(kept);
    }

    @Test
    void submit_apiRefusing_keepsTheMatchOnThisDevice() {
        MatchRepository matches = new FallbackMatchRepository(
                remoteFailingWith(new ApiProblemException(404, "/problems/not-found", "Unknown agent")), local);

        matches.submit(SUBMISSION, Optional.empty());

        assertThat(local.byAgent("agent-1")).hasSize(1);
    }

    @Test
    void find_matchKeptOnThisDevice_isFoundWithoutTheApi() {
        MatchRepository matches = new FallbackMatchRepository(
                remoteFailingWith(new ApiUnavailableException("down")), local);
        MatchRecord kept = matches.submit(SUBMISSION, Optional.empty());

        assertThat(matches.find(kept.id())).contains(kept);
    }

    @Test
    void page_apiAnswering_showsTheApiBoard() {
        LeaderboardRepository boards = new FallbackLeaderboardRepository(query -> pageOf(40), query -> pageOf(11));

        assertThat(boards.page(QUERY).entries().totalElements()).isEqualTo(40);
    }

    @Test
    void page_apiUnreachable_showsTheLocalBoard() {
        LeaderboardRepository boards = new FallbackLeaderboardRepository(query -> {
            throw new ApiUnavailableException("down");
        }, query -> pageOf(11));

        assertThat(boards.page(QUERY).entries().totalElements()).isEqualTo(11);
    }
}
