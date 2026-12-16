package dev.erizo.firewall.api.web;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import dev.erizo.firewall.application.DeleteDraftMatchUseCase;
import dev.erizo.firewall.application.GetMatchUseCase;
import dev.erizo.firewall.application.SubmitMatchUseCase;
import dev.erizo.firewall.community.MatchMode;
import dev.erizo.firewall.community.MatchRecord;
import dev.erizo.firewall.community.MatchStatus;
import dev.erizo.firewall.community.MatchSubmission;
import dev.erizo.firewall.community.RecordedCommand;
import dev.erizo.firewall.defense.TargetStrategyKind;
import dev.erizo.firewall.defense.TowerKind;
import dev.erizo.firewall.defense.UpgradeKind;
import dev.erizo.firewall.shared.GridPosition;
import dev.erizo.firewall.shared.Seed;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import dev.erizo.firewall.api.security.JwtConfiguration;
import dev.erizo.firewall.api.security.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

@WebMvcTest(MatchController.class)
@Import({SecurityConfig.class, JwtConfiguration.class})
class MatchControllerTest {

    private static final String SUBMISSION = """
            {"agentId":"agent-1","mapId":"treehouse-grove","seed":42,"mode":"standard",
             "wavesCleared":8,"nodeIntegrity":18,"clientScore":5932,
             "commands":[
               {"tick":5,"type":"placeTower","payload":{"x":4,"y":4,"tower":"spike-wall"}},
               {"tick":40,"type":"callWave"},
               {"tick":900,"type":"upgradeTower","payload":{"x":4,"y":4,"upgrade":"extended-range"}},
               {"tick":1200,"type":"changeTarget","payload":{"x":4,"y":4,"strategy":"strongest"}},
               {"tick":1500,"type":"sellTower","payload":{"x":4,"y":4}}]}
            """;

    private static final MatchRecord STORED = new MatchRecord("match-1", "agent-1", "treehouse-grove", new Seed(42),
            MatchMode.STANDARD, LocalDate.parse("2026-12-09"), 8, 18, 5932, MatchStatus.PENDING_VALIDATION, List.of());

    private static final RequestPostProcessor AGENT_1 = jwt().jwt(token -> token.subject("agent-1"));

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private SubmitMatchUseCase submitMatch;

    @MockitoBean
    private GetMatchUseCase getMatch;

    @MockitoBean
    private DeleteDraftMatchUseCase deleteDraftMatch;

    private ResultActions submit(String idempotencyKey) throws Exception {
        given(submitMatch.submit(any(), any())).willReturn(STORED);
        var request = post("/api/v1/matches").contentType(MediaType.APPLICATION_JSON).content(SUBMISSION)
                .with(AGENT_1);
        return mvc.perform(idempotencyKey == null ? request : request.header("Idempotency-Key", idempotencyKey));
    }

    @Test
    void submit_returnsCreatedPointingToTheMatch() throws Exception {
        submit(null)
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/v1/matches/match-1"));
    }

    @Test
    void submit_returnsTheMatchPendingValidation() throws Exception {
        submit(null).andExpect(jsonPath("$.status").value("pending-validation"));
    }

    @Test
    void submit_readsEveryCommandType() throws Exception {
        submit(null);

        ArgumentCaptor<MatchSubmission> captured = ArgumentCaptor.forClass(MatchSubmission.class);
        verify(submitMatch).submit(captured.capture(), any());
        GridPosition spot = new GridPosition(4, 4);
        assertThat(captured.getValue().commands()).containsExactly(
                RecordedCommand.placeTower(5, TowerKind.SPIKE_WALL, spot),
                RecordedCommand.callWave(40),
                RecordedCommand.upgradeTower(900, spot, UpgradeKind.EXTENDED_RANGE),
                RecordedCommand.changeTarget(1200, spot, TargetStrategyKind.STRONGEST),
                RecordedCommand.sellTower(1500, spot));
    }

    @Test
    void submit_passesTheIdempotencyKey() throws Exception {
        submit("retry-7");

        verify(submitMatch).submit(any(), eq(Optional.of("retry-7")));
    }

    @Test
    void submit_withoutIdempotencyKey_passesNone() throws Exception {
        submit(null);

        verify(submitMatch).submit(any(), eq(Optional.empty()));
    }

    @Test
    void match_returnsTheMatch() throws Exception {
        given(getMatch.find("match-1")).willReturn(STORED);

        mvc.perform(get("/api/v1/matches/match-1").with(AGENT_1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mode").value("standard"))
                .andExpect(jsonPath("$.date").value("2026-12-09"));
    }

    @Test
    void delete_returnsNoContent() throws Exception {
        given(getMatch.find("match-1")).willReturn(STORED);

        mvc.perform(delete("/api/v1/matches/match-1").with(AGENT_1)).andExpect(status().isNoContent());
    }

    @Test
    void delete_withdrawsTheDraft() throws Exception {
        given(getMatch.find("match-1")).willReturn(STORED);

        mvc.perform(delete("/api/v1/matches/match-1").with(AGENT_1));

        verify(deleteDraftMatch).delete("match-1");
    }

    @Test
    void match_ofAnotherAgent_isForbidden() throws Exception {
        given(getMatch.find("match-1")).willReturn(STORED);

        mvc.perform(get("/api/v1/matches/match-1").with(jwt().jwt(token -> token.subject("agent-2"))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.type").value("/problems/forbidden"));
    }

    @Test
    void delete_ofAnotherAgent_isForbiddenAndKeepsTheMatch() throws Exception {
        given(getMatch.find("match-1")).willReturn(STORED);

        mvc.perform(delete("/api/v1/matches/match-1").with(jwt().jwt(token -> token.subject("agent-2"))));

        verify(deleteDraftMatch, never()).delete(any());
    }

    @Test
    void submit_forAnotherAgent_isForbidden() throws Exception {
        mvc.perform(post("/api/v1/matches").contentType(MediaType.APPLICATION_JSON).content(SUBMISSION)
                        .with(jwt().jwt(token -> token.subject("agent-2"))))
                .andExpect(status().isForbidden());
    }
}