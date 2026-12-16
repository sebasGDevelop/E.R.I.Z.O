package dev.erizo.firewall.api.web;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import dev.erizo.firewall.application.AchievementsUseCase;
import dev.erizo.firewall.application.DeleteDraftMatchUseCase;
import dev.erizo.firewall.application.GetContentUseCase;
import dev.erizo.firewall.application.GetDailyChallengeUseCase;
import dev.erizo.firewall.application.GetLeaderboardPageUseCase;
import dev.erizo.firewall.application.GetMatchUseCase;
import dev.erizo.firewall.application.GetProfileUseCase;
import dev.erizo.firewall.application.PageQuery;
import dev.erizo.firewall.application.RecordHeartbeatUseCase;
import dev.erizo.firewall.application.RegisterAgentUseCase;
import dev.erizo.firewall.application.SubmitMatchUseCase;
import dev.erizo.firewall.community.AliasTakenException;
import dev.erizo.firewall.community.DuplicateDailyMatchException;
import dev.erizo.firewall.community.MatchMode;
import dev.erizo.firewall.community.MatchNotDraftException;
import dev.erizo.firewall.community.MatchRecord;
import dev.erizo.firewall.community.MatchStatus;
import dev.erizo.firewall.community.UnknownAgentException;
import dev.erizo.firewall.shared.Seed;
import java.time.LocalDate;
import java.util.List;
import dev.erizo.firewall.content.UnknownMapException;
import dev.erizo.firewall.api.security.JwtConfiguration;
import dev.erizo.firewall.api.security.SecurityConfig;
import dev.erizo.firewall.api.security.SessionService;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@WebMvcTest
@Import({SecurityConfig.class, JwtConfiguration.class})
class ProblemDetailsHandlerTest {

    private static final String DAILY_MATCH = """
            {"agentId":"agent-1","mapId":"root-cellar","seed":7,"mode":"daily",
             "wavesCleared":8,"nodeIntegrity":10,"clientScore":6100,"commands":[]}
            """;

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private RegisterAgentUseCase registerAgent;
    @MockitoBean
    private GetProfileUseCase profiles;
    @MockitoBean
    private RecordHeartbeatUseCase heartbeats;
    @MockitoBean
    private AchievementsUseCase achievements;
    @MockitoBean
    private GetContentUseCase contentQueries;
    @MockitoBean
    private GetDailyChallengeUseCase dailyChallenges;
    @MockitoBean
    private SubmitMatchUseCase submitMatch;
    @MockitoBean
    private GetMatchUseCase getMatch;
    @MockitoBean
    private DeleteDraftMatchUseCase deleteDraftMatch;
    @MockitoBean
    private GetLeaderboardPageUseCase leaderboards;
    @MockitoBean
    private SessionService sessions;

    private ResultActions perform(MockHttpServletRequestBuilder request) throws Exception {
        return mvc.perform(request.accept(MediaType.APPLICATION_JSON).with(jwt().jwt(token -> token.subject("agent-1"))));
    }

    private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String body) {
        return request.contentType(MediaType.APPLICATION_JSON).content(body);
    }

    @Test
    void unknownAgent_isNotFoundAsProblemDetails() throws Exception {
        given(profiles.agent("nobody")).willThrow(new UnknownAgentException("Unknown agent: nobody"));

        perform(get("/api/v1/agents/nobody"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("/problems/not-found"))
                .andExpect(jsonPath("$.title").value("Not found"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Unknown agent: nobody"))
                .andExpect(jsonPath("$.instance").value("/api/v1/agents/nobody"));
    }

    @Test
    void unknownMap_isNotFound() throws Exception {
        given(contentQueries.map("sunflower-field")).willThrow(new UnknownMapException("Unknown map: sunflower-field"));

        perform(get("/api/v1/maps/sunflower-field")).andExpect(status().isNotFound());
    }

    @Test
    void unknownRoute_isNotFoundAsProblemDetails() throws Exception {
        perform(get("/api/v1/carrots"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("/problems/not-found"));
    }

    @Test
    void sizeAboveTheLimit_isInvalid() throws Exception {
        perform(get("/api/v1/maps").param("size", "500"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("/problems/invalid-request"))
                .andExpect(jsonPath("$.detail").value("Size must be between 1 and " + PageQuery.MAX_SIZE));
    }

    @Test
    void pageThatIsNotANumber_isInvalid() throws Exception {
        perform(get("/api/v1/towers").param("page", "first"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("/problems/invalid-request"));
    }

    @Test
    void leaderboardWithoutMap_isInvalid() throws Exception {
        perform(get("/api/v1/leaderboards/weekly/entries"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("/problems/invalid-request"))
                .andExpect(jsonPath("$.instance").value("/api/v1/leaderboards/weekly/entries"));
    }

    @Test
    void unknownBoard_isInvalid() throws Exception {
        perform(get("/api/v1/leaderboards/monthly/entries").param("map", "treehouse-grove"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Unknown board: monthly"));
    }

    @Test
    void dateThatIsNotADate_isInvalid() throws Exception {
        perform(get("/api/v1/daily-challenges/yesterday")).andExpect(status().isBadRequest());
    }

    @Test
    void malformedJson_isInvalidWithoutParserDetails() throws Exception {
        perform(json(post("/api/v1/matches"), "{\"agentId\": "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("/problems/invalid-request"))
                .andExpect(jsonPath("$.detail", not(containsString("jackson"))));
    }

    @Test
    void unknownCommandType_isInvalid() throws Exception {
        String body = DAILY_MATCH.replace("\"commands\":[]", "\"commands\":[{\"tick\":3,\"type\":\"plantCarrot\"}]");

        perform(json(post("/api/v1/matches"), body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Unknown command type: plantCarrot"));
    }

    @Test
    void placeTowerWithoutTower_isInvalid() throws Exception {
        String body = DAILY_MATCH.replace("\"commands\":[]",
                "\"commands\":[{\"tick\":3,\"type\":\"placeTower\",\"payload\":{\"x\":1,\"y\":1}}]");

        perform(json(post("/api/v1/matches"), body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Command at tick 3: tower is required"));
    }

    @Test
    void missingSeed_isInvalid() throws Exception {
        perform(json(post("/api/v1/matches"), DAILY_MATCH.replace("\"seed\":7,", "")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("seed is required"));
    }

    @Test
    void secondDailyMatch_isAConflict() throws Exception {
        given(submitMatch.submit(any(), any())).willThrow(
                new DuplicateDailyMatchException("The agent already played the daily challenge of 2026-12-09"));

        perform(json(post("/api/v1/matches"), DAILY_MATCH))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("/problems/duplicate-daily-match"))
                .andExpect(jsonPath("$.title").value("Daily match already submitted"))
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void aliasTaken_isAConflict() throws Exception {
        given(registerAgent.register(any(), any())).willThrow(new AliasTakenException("Alias already taken: Agent Yam"));

        perform(json(post("/api/v1/agents"), "{\"alias\":\"Agent Yam\",\"password\":\"long-enough-secret\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("/problems/alias-taken"));
    }

    @Test
    void deletingAValidatedMatch_isAConflict() throws Exception {
        given(getMatch.find("match-1")).willReturn(new MatchRecord("match-1", "agent-1", "root-cellar", new Seed(7),
                MatchMode.STANDARD, LocalDate.parse("2026-12-09"), 8, 18, 5932, MatchStatus.VALIDATED, List.of()));
        willThrow(new MatchNotDraftException("Only a match pending validation can be deleted"))
                .given(deleteDraftMatch).delete("match-1");

        perform(delete("/api/v1/matches/match-1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("/problems/match-not-draft"));
    }

    @Test
    void unexpectedFailure_hidesItsCause() throws Exception {
        given(getMatch.find("match-1")).willThrow(new IllegalStateException("connection pool exhausted"));

        perform(get("/api/v1/matches/match-1"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("/problems/internal-error"))
                .andExpect(jsonPath("$.detail").value("The server could not complete the request"))
                .andExpect(content().string(not(containsString("IllegalStateException"))))
                .andExpect(content().string(not(containsString("pool"))));
    }

    @Test
    void wrongMethod_isProblemDetails() throws Exception {
        perform(delete("/api/v1/towers"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));
    }
}
