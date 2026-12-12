package dev.erizo.firewall.infrastructure.local;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.erizo.firewall.application.LeaderboardPage;
import dev.erizo.firewall.application.LeaderboardQuery;
import dev.erizo.firewall.application.PageQuery;
import dev.erizo.firewall.community.AgentProfile;
import dev.erizo.firewall.community.DuplicateDailyMatchException;
import dev.erizo.firewall.community.LeaderboardEntry;
import dev.erizo.firewall.community.LeaderboardPeriod;
import dev.erizo.firewall.community.MatchMode;
import dev.erizo.firewall.community.MatchRecord;
import dev.erizo.firewall.community.MatchSubmission;
import dev.erizo.firewall.community.RankedEntry;
import dev.erizo.firewall.community.UnknownMatchException;
import dev.erizo.firewall.infrastructure.content.BundledTrainingAgents;
import dev.erizo.firewall.shared.Seed;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class LocalCommunityTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-09T10:00:00Z"), ZoneOffset.UTC);
    private static final AgentProfile YOU = new AgentProfile("local-player", "You", null, CLOCK.instant());
    private static final String MAP = "treehouse-grove";

    private final InMemoryMatchRepository matches = new InMemoryMatchRepository(CLOCK);
    private final InMemoryLeaderboardRepository boards =
            new InMemoryLeaderboardRepository(matches, new BundledTrainingAgents(), YOU, CLOCK);

    private MatchRecord play(MatchMode mode, long score) {
        return matches.submit(new MatchSubmission(YOU.id(), MAP, new Seed(0), mode, 8, 12, score, List.of()),
                Optional.empty());
    }

    private LeaderboardPage weekly(PageQuery page) {
        return boards.page(new LeaderboardQuery(LeaderboardPeriod.WEEKLY, MAP, Optional.empty(),
                Optional.of(YOU.id()), page));
    }

    @Test
    void submit_keepsTheMatchForFindAndProfile() {
        MatchRecord match = play(MatchMode.STANDARD, 5000);

        assertThat(matches.find(match.id())).contains(match);
    }

    @Test
    void submit_sameIdempotencyKey_keepsOneMatch() {
        MatchSubmission submission = new MatchSubmission(YOU.id(), MAP, new Seed(0), MatchMode.STANDARD, 8, 12, 5000,
                List.of());
        matches.submit(submission, Optional.of("key-1"));
        matches.submit(submission, Optional.of("key-1"));

        assertThat(matches.byAgent(YOU.id())).hasSize(1);
    }

    @Test
    void submit_secondDailyMatchOfTheDay_isRefused() {
        play(MatchMode.DAILY, 5000);

        assertThatThrownBy(() -> play(MatchMode.DAILY, 5100)).isInstanceOf(DuplicateDailyMatchException.class);
    }

    @Test
    void deleteDraft_removesTheMatch() {
        MatchRecord match = play(MatchMode.STANDARD, 5000);

        matches.deleteDraft(match.id());

        assertThat(matches.find(match.id())).isEmpty();
    }

    @Test
    void page_ranksThePlayerAmongTheBundledTrainingAgents() {
        play(MatchMode.STANDARD, 5850);

        assertThat(weekly(PageQuery.first()).requester()).map(RankedEntry::rank).contains(2);
    }

    @Test
    void page_requesterBelowThePage_isStillReturned() {
        play(MatchMode.STANDARD, 100);

        LeaderboardPage page = weekly(new PageQuery(0, 3));

        assertThat(page.requester()).map(ranked -> ranked.entry().agentName()).contains("You");
    }

    @Test
    void page_keepsThePlayersBestMatchOnly() {
        play(MatchMode.STANDARD, 100);
        play(MatchMode.STANDARD, 4000);

        assertThat(weekly(PageQuery.first()).entries().totalElements()).isEqualTo(12);
    }

    @Test
    void page_noMatchYet_showsTheTrainingAgents() {
        assertThat(weekly(PageQuery.first()).entries().content()).allMatch(ranked -> ranked.entry().trainingAgent());
    }

    @Test
    void page_dailyBoard_hasNoTrainingAgents() {
        LeaderboardPage page = boards.page(new LeaderboardQuery(LeaderboardPeriod.DAILY, MAP, Optional.empty(),
                Optional.empty(), PageQuery.first()));

        assertThat(page.entries().content()).isEmpty();
    }

    @Test
    void profile_addsUpTheSessionsMatches() {
        play(MatchMode.STANDARD, 5000);
        play(MatchMode.DAILY, 6100);

        assertThat(new InMemoryProfileRepository(matches, CLOCK).profile(YOU.id()).bestScore()).isEqualTo(6100);
    }

    @Test
    void trainingAgents_levelWithoutSeedFile_hasNone() {
        assertThat(new BundledTrainingAgents().findByMap("no-such-level")).isEmpty();
    }

    @Test
    void trainingAgents_bundledLevel_areAllTrainingAgentsOfThatLevel() {
        assertThat(new BundledTrainingAgents().findByMap(MAP))
                .hasSize(11)
                .allMatch(LeaderboardEntry::trainingAgent)
                .allMatch(entry -> entry.mapId().equals(MAP));
    }

    @Test
    void deleteDraft_unknownMatch_isRejected() {
        assertThatThrownBy(() -> matches.deleteDraft("local-9"))
                .isInstanceOf(UnknownMatchException.class);
    }

}
