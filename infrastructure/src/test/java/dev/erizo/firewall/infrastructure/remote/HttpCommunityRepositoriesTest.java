package dev.erizo.firewall.infrastructure.remote;

import static dev.erizo.firewall.infrastructure.remote.ApiStub.json;
import static dev.erizo.firewall.infrastructure.remote.ApiStub.problem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.erizo.firewall.application.LeaderboardPage;
import dev.erizo.firewall.application.LeaderboardQuery;
import dev.erizo.firewall.application.PageQuery;
import dev.erizo.firewall.community.DuplicateDailyMatchException;
import dev.erizo.firewall.community.LeaderboardEntry;
import dev.erizo.firewall.community.LeaderboardPeriod;
import dev.erizo.firewall.community.MatchMode;
import dev.erizo.firewall.community.MatchNotDraftException;
import dev.erizo.firewall.community.MatchRecord;
import dev.erizo.firewall.community.MatchStatus;
import dev.erizo.firewall.community.MatchSubmission;
import dev.erizo.firewall.community.Profile;
import dev.erizo.firewall.community.RankedEntry;
import dev.erizo.firewall.community.RecordedCommand;
import dev.erizo.firewall.community.UnknownAgentException;
import dev.erizo.firewall.community.UnknownMatchException;
import dev.erizo.firewall.defense.TowerKind;
import dev.erizo.firewall.defense.UpgradeKind;
import dev.erizo.firewall.shared.GridPosition;
import dev.erizo.firewall.shared.Seed;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class HttpCommunityRepositoriesTest {

    private static final String STORED_MATCH = """
            {"id":"match-1","agentId":"agent-1","mapId":"treehouse-grove","seed":0,"mode":"standard",
             "date":"2026-12-09","wavesCleared":8,"nodeIntegrity":14,"score":5437,"status":"pending-validation"}
            """;
    private static final MatchSubmission SUBMISSION = new MatchSubmission("agent-1", "treehouse-grove", new Seed(0),
            MatchMode.STANDARD, 8, 14, 5437, List.of(
                    RecordedCommand.placeTower(5, TowerKind.SCANNER_LENS, new GridPosition(3, 2)),
                    RecordedCommand.upgradeTower(70, new GridPosition(3, 2), UpgradeKind.EXTENDED_RANGE),
                    RecordedCommand.callWave(90)));

    private final ApiStub api = new ApiStub();

    @AfterEach
    void stop() throws IOException {
        api.close();
    }

    private JsonNode sentBody(RecordedRequest request) throws IOException {
        return new ObjectMapper().readTree(request.getBody().readUtf8());
    }

    @Test
    void submit_returnsTheStoredMatch() {
        api.answer("matches", json(201, STORED_MATCH));

        MatchRecord match = new HttpMatchRepository(api.client()).submit(SUBMISSION, Optional.empty());

        assertThat(match).isEqualTo(new MatchRecord("match-1", "agent-1", "treehouse-grove", new Seed(0),
                MatchMode.STANDARD, LocalDate.parse("2026-12-09"), 8, 14, 5437, MatchStatus.PENDING_VALIDATION,
                List.of()));
    }

    @Test
    void submit_sendsTheCommandsInTheContractShape() throws IOException {
        api.answer("matches", json(201, STORED_MATCH));

        new HttpMatchRepository(api.client()).submit(SUBMISSION, Optional.empty());

        assertThat(sentBody(api.takeRequest())).isEqualTo(new ObjectMapper().readTree("""
                {"agentId":"agent-1","mapId":"treehouse-grove","seed":0,"mode":"standard",
                 "wavesCleared":8,"nodeIntegrity":14,"clientScore":5437,"commands":[
                   {"tick":5,"type":"placeTower","payload":{"x":3,"y":2,"tower":"scanner-lens"}},
                   {"tick":70,"type":"upgradeTower","payload":{"x":3,"y":2,"upgrade":"extended-range"}},
                   {"tick":90,"type":"callWave"}]}
                """));
    }

    @Test
    void submit_sendsTheIdempotencyKey() {
        api.answer("matches", json(201, STORED_MATCH));

        new HttpMatchRepository(api.client()).submit(SUBMISSION, Optional.of("key-1"));

        assertThat(api.takeRequest().getHeader("Idempotency-Key")).isEqualTo("key-1");
    }

    @Test
    void submit_secondDailyMatch_isADuplicateDailyMatch() {
        api.answer("matches", problem(409, "duplicate-daily-match", "Already played"));

        assertThatThrownBy(() -> new HttpMatchRepository(api.client()).submit(SUBMISSION, Optional.empty()))
                .isInstanceOf(DuplicateDailyMatchException.class)
                .hasMessage("Already played");
    }

    @Test
    void submit_invalidMatch_keepsTheProblem() {
        api.answer("matches", problem(400, "invalid-request", "seed is required"));

        assertThatThrownBy(() -> new HttpMatchRepository(api.client()).submit(SUBMISSION, Optional.empty()))
                .isInstanceOf(ApiProblemException.class)
                .hasMessage("seed is required");
    }

    @Test
    void find_unknownMatch_isEmpty() {
        assertThat(new HttpMatchRepository(api.client()).find("match-9")).isEmpty();
    }

    @Test
    void find_storedMatch_isRead() {
        api.answer("matches/match-1", STORED_MATCH);

        assertThat(new HttpMatchRepository(api.client()).find("match-1")).map(MatchRecord::score).contains(5437L);
    }

    @Test
    void deleteDraft_sendsADelete() {
        api.answer("matches/match-1", json(204, ""));

        new HttpMatchRepository(api.client()).deleteDraft("match-1");

        assertThat(api.takeRequest().getMethod()).isEqualTo("DELETE");
    }

    @Test
    void deleteDraft_validatedMatch_isNotADraft() {
        api.answer("matches/match-1", problem(409, "match-not-draft", "Only a draft"));

        assertThatThrownBy(() -> new HttpMatchRepository(api.client()).deleteDraft("match-1"))
                .isInstanceOf(MatchNotDraftException.class);
    }

    @Test
    void page_asksForTheBoardMapGroupAgentAndPage() {
        api.answer("leaderboards/all-time/entries", "{\"content\":[],\"page\":1,\"size\":5,\"totalElements\":0}");

        new HttpLeaderboardRepository(api.client()).page(new LeaderboardQuery(LeaderboardPeriod.ALL_TIME,
                "root-cellar", Optional.of("potato-patch"), Optional.of("agent 1"), new PageQuery(1, 5)));

        assertThat(api.takeRequest().getPath()).isEqualTo(
                "/api/v1/leaderboards/all-time/entries?map=root-cellar&page=1&size=5&group=potato-patch&agent=agent%201");
    }

    @Test
    void page_readsTheRowsAndTheRequester() {
        api.answer("leaderboards/weekly/entries", """
                {"content":[{"rank":1,"alias":"Agent Spinelock","mapId":"root-cellar","wavesCleared":8,
                             "nodeIntegrity":18,"score":5932,"trainingAgent":true}],
                 "page":0,"size":1,"totalElements":12,"totalPages":12,
                 "requester":{"rank":9,"alias":"Agent Yam","group":"potato-patch","mapId":"root-cellar",
                              "wavesCleared":6,"nodeIntegrity":0,"score":3010,"trainingAgent":false}}
                """);

        LeaderboardPage page = new HttpLeaderboardRepository(api.client()).page(new LeaderboardQuery(
                LeaderboardPeriod.WEEKLY, "root-cellar", Optional.empty(), Optional.of("agent-1"), new PageQuery(0, 1)));

        assertThat(page.requester()).contains(new RankedEntry(9,
                LeaderboardEntry.player("Agent Yam", "potato-patch", "root-cellar", 6, 0, 3010)));
    }

    @Test
    void page_countsTheWholeBoard() {
        api.answer("leaderboards/weekly/entries", "{\"content\":[],\"page\":0,\"size\":20,\"totalElements\":12}");

        LeaderboardPage page = new HttpLeaderboardRepository(api.client()).page(new LeaderboardQuery(
                LeaderboardPeriod.WEEKLY, "root-cellar", Optional.empty(), Optional.empty(), PageQuery.first()));

        assertThat(page.entries().totalElements()).isEqualTo(12);
    }

    @Test
    void profile_readsTheFigures() {
        api.answer("agents/agent-1/profile",
                "{\"activeMinutes\":42,\"matches\":7,\"wins\":4,\"bestScore\":5853,\"dailyStreak\":2}");

        assertThat(new HttpProfileRepository(api.client()).profile("agent-1")).isEqualTo(new Profile(42, 7, 4, 5853, 2));
    }

    @Test
    void profile_unknownAgent_isAnUnknownAgent() {
        assertThatThrownBy(() -> new HttpProfileRepository(api.client()).profile("nobody"))
                .isInstanceOf(UnknownAgentException.class);
    }

    @Test
    void submit_answerThatNeverComes_isUnavailable() {
        api.silent("matches");

        assertThatThrownBy(() -> new HttpMatchRepository(api.impatientClient()).submit(SUBMISSION, Optional.empty()))
                .isInstanceOf(ApiUnavailableException.class);
    }

    @Test
    void find_answerThatNeverComes_isUnavailable() {
        api.silent("matches/match-1");

        assertThatThrownBy(() -> new HttpMatchRepository(api.impatientClient()).find("match-1"))
                .isInstanceOf(ApiUnavailableException.class);
    }

    @Test
    void deleteDraft_unknownMatch_isAnUnknownMatch() {
        assertThatThrownBy(() -> new HttpMatchRepository(api.client()).deleteDraft("match-9"))
                .isInstanceOf(UnknownMatchException.class);
    }

    @Test
    void page_unknownLevel_keepsTheNotFoundProblem() {
        api.answer("leaderboards/weekly/entries", problem(404, "unknown-map", "No such level"));

        assertThatThrownBy(() -> new HttpLeaderboardRepository(api.client()).page(new LeaderboardQuery(
                LeaderboardPeriod.WEEKLY, "sunflower-field", Optional.empty(), Optional.empty(), PageQuery.first())))
                .isInstanceOf(ApiProblemException.class)
                .hasMessage("No such level");
    }

    @Test
    void page_answerThatNeverComes_isUnavailable() {
        api.silent("leaderboards/weekly/entries");

        assertThatThrownBy(() -> new HttpLeaderboardRepository(api.impatientClient()).page(new LeaderboardQuery(
                LeaderboardPeriod.WEEKLY, "root-cellar", Optional.empty(), Optional.empty(), PageQuery.first())))
                .isInstanceOf(ApiUnavailableException.class);
    }}
