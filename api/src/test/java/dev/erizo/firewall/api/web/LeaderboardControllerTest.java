package dev.erizo.firewall.api.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import dev.erizo.firewall.application.GetLeaderboardPageUseCase;
import dev.erizo.firewall.application.LeaderboardPage;
import dev.erizo.firewall.application.LeaderboardQuery;
import dev.erizo.firewall.application.Page;
import dev.erizo.firewall.application.PageQuery;
import dev.erizo.firewall.community.LeaderboardEntry;
import dev.erizo.firewall.community.LeaderboardPeriod;
import dev.erizo.firewall.community.RankedEntry;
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
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(LeaderboardController.class)
@Import({SecurityConfig.class, JwtConfiguration.class})
class LeaderboardControllerTest {

    private static final String MAP = "treehouse-grove";
    private static final RankedEntry SPINELOCK =
            new RankedEntry(1, LeaderboardEntry.trainingAgent("Agent Spinelock", MAP, 8, 18, 5932));
    private static final RankedEntry TRUFFLE =
            new RankedEntry(14, LeaderboardEntry.player("Agent Truffle", "potato-patch", MAP, 6, 0, 3100));

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private GetLeaderboardPageUseCase leaderboards;

    private void boardWith(Optional<RankedEntry> requester) {
        Page<RankedEntry> page = new Page<>(List.of(SPINELOCK), 0, 1, 15);
        given(leaderboards.page(any())).willReturn(new LeaderboardPage(page, requester));
    }

    @Test
    void entries_readsTheBoardMapGroupAgentAndPage() throws Exception {
        boardWith(Optional.empty());

        mvc.perform(get("/api/v1/leaderboards/all-time/entries")
                .param("map", MAP).param("group", "potato-patch").param("agent", "agent-1")
                .param("page", "2").param("size", "5"));

        ArgumentCaptor<LeaderboardQuery> query = ArgumentCaptor.forClass(LeaderboardQuery.class);
        verify(leaderboards).page(query.capture());
        assertThat(query.getValue()).isEqualTo(new LeaderboardQuery(LeaderboardPeriod.ALL_TIME, MAP,
                Optional.of("potato-patch"), Optional.of("agent-1"), new PageQuery(2, 5)));
    }

    @Test
    void entries_showsTheRankedRows() throws Exception {
        boardWith(Optional.empty());

        mvc.perform(get("/api/v1/leaderboards/weekly/entries").param("map", MAP))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].alias").value("Agent Spinelock"))
                .andExpect(jsonPath("$.content[0].trainingAgent").value(true))
                .andExpect(jsonPath("$.content[0].group").doesNotExist())
                .andExpect(jsonPath("$.totalElements").value(15));
    }

    @Test
    void entries_requesterRanked_includesTheirEntry() throws Exception {
        boardWith(Optional.of(TRUFFLE));

        mvc.perform(get("/api/v1/leaderboards/weekly/entries").param("map", MAP).param("agent", "agent-1"))
                .andExpect(jsonPath("$.requester.rank").value(14))
                .andExpect(jsonPath("$.requester.group").value("potato-patch"));
    }

    @Test
    void entries_noRequester_leavesTheFieldOut() throws Exception {
        boardWith(Optional.empty());

        mvc.perform(get("/api/v1/leaderboards/daily/entries").param("map", MAP))
                .andExpect(jsonPath("$.requester").doesNotExist());
    }
}
