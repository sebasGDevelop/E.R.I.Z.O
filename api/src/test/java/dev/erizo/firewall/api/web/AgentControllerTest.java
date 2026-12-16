package dev.erizo.firewall.api.web;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import dev.erizo.firewall.application.GetProfileUseCase;
import dev.erizo.firewall.application.RecordHeartbeatUseCase;
import dev.erizo.firewall.application.RegisterAgentUseCase;
import dev.erizo.firewall.community.AgentProfile;
import dev.erizo.firewall.community.Profile;
import java.time.Instant;
import dev.erizo.firewall.api.security.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@WebMvcTest(AgentController.class)
@Import(SecurityConfig.class)
class AgentControllerTest {

    private static final AgentProfile TRUFFLE =
            new AgentProfile("agent-1", "Agent Truffle", "potato-patch", Instant.parse("2026-12-09T10:00:00Z"));

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private RegisterAgentUseCase registerAgent;

    @MockitoBean
    private GetProfileUseCase profiles;

    @MockitoBean
    private RecordHeartbeatUseCase heartbeats;

    private ResultActions register() throws Exception {
        given(registerAgent.register("Agent Truffle", "potato-patch")).willReturn(TRUFFLE);
        return mvc.perform(post("/api/v1/agents").contentType(MediaType.APPLICATION_JSON)
                .content("{\"alias\":\"Agent Truffle\",\"group\":\"potato-patch\"}"));
    }

    @Test
    void register_returnsCreated() throws Exception {
        register().andExpect(status().isCreated());
    }

    @Test
    void register_pointsToTheNewAgent() throws Exception {
        register().andExpect(header().string("Location", "http://localhost/api/v1/agents/agent-1"));
    }

    @Test
    void register_returnsTheAgent() throws Exception {
        register().andExpect(jsonPath("$.alias").value("Agent Truffle"));
    }

    @Test
    void agent_returnsTheAgent() throws Exception {
        given(profiles.agent("agent-1")).willReturn(TRUFFLE);

        mvc.perform(get("/api/v1/agents/agent-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.createdAt").value("2026-12-09T10:00:00Z"));
    }

    @Test
    void agent_withoutGroup_leavesTheFieldOut() throws Exception {
        given(profiles.agent("agent-2")).willReturn(new AgentProfile("agent-2", "Agent Yam", null, TRUFFLE.createdAt()));

        mvc.perform(get("/api/v1/agents/agent-2")).andExpect(jsonPath("$.group").doesNotExist());
    }

    @Test
    void profile_returnsTheFigures() throws Exception {
        given(profiles.profile("agent-1")).willReturn(new Profile(42, 7, 4, 5853, 2));

        mvc.perform(get("/api/v1/agents/agent-1/profile"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bestScore").value(5853));
    }

    @Test
    void heartbeat_returnsNoContent() throws Exception {
        mvc.perform(post("/api/v1/agents/agent-1/heartbeats")).andExpect(status().isNoContent());
    }

    @Test
    void heartbeat_recordsItForTheAgent() throws Exception {
        mvc.perform(post("/api/v1/agents/agent-1/heartbeats"));

        verify(heartbeats).record("agent-1");
    }
}
