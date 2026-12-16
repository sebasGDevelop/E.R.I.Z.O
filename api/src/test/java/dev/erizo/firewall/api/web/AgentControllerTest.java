package dev.erizo.firewall.api.web;

import static org.hamcrest.Matchers.startsWith;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.mockito.BDDMockito.given;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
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
import dev.erizo.firewall.api.security.JwtConfiguration;
import dev.erizo.firewall.api.security.SecurityConfig;
import dev.erizo.firewall.api.security.SessionService;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@WebMvcTest(AgentController.class)
@Import({SecurityConfig.class, JwtConfiguration.class})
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
    @MockitoBean
    private SessionService sessions;

    private ResultActions register() throws Exception {
        given(registerAgent.register("Agent Truffle", "potato-patch")).willReturn(TRUFFLE);
        return mvc.perform(post("/api/v1/agents").contentType(MediaType.APPLICATION_JSON)
                .content("{\"alias\":\"Agent Truffle\",\"group\":\"potato-patch\",\"password\":\"long-enough-secret\"}"));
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

        mvc.perform(get("/api/v1/agents/agent-1/profile").with(jwt().jwt(token -> token.subject("agent-1"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bestScore").value(5853));
    }

    @Test
    void heartbeat_returnsNoContent() throws Exception {
        mvc.perform(post("/api/v1/agents/agent-1/heartbeats").with(jwt().jwt(token -> token.subject("agent-1")))).andExpect(status().isNoContent());
    }

    @Test
    void heartbeat_recordsItForTheAgent() throws Exception {
        mvc.perform(post("/api/v1/agents/agent-1/heartbeats").with(jwt().jwt(token -> token.subject("agent-1"))));

        verify(heartbeats).record("agent-1");
    }

    @Test
    void register_storesThePasswordOfTheNewAgent() throws Exception {
        register();

        verify(sessions).storePassword("agent-1", "Agent Truffle", "long-enough-secret");
    }

    @Test
    void register_withoutPassword_isInvalid() throws Exception {
        mvc.perform(post("/api/v1/agents").contentType(MediaType.APPLICATION_JSON).content("{\"alias\":\"Agent Yam\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void profile_withoutToken_isUnauthorizedProblem() throws Exception {
        mvc.perform(get("/api/v1/agents/agent-1/profile"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", startsWith("Bearer")))
                .andExpect(jsonPath("$.type").value("/problems/unauthorized"));
    }

    @Test
    void profile_withGarbledToken_isUnauthorized() throws Exception {
        mvc.perform(get("/api/v1/agents/agent-1/profile").header("Authorization", "Bearer not.a.token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void profile_ofAnotherAgent_isForbiddenProblem() throws Exception {
        mvc.perform(get("/api/v1/agents/agent-1/profile").with(jwt().jwt(token -> token.subject("agent-2"))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.type").value("/problems/forbidden"));
    }

    @Test
    void heartbeat_forAnotherAgent_isForbiddenAndNotRecorded() throws Exception {
        mvc.perform(post("/api/v1/agents/agent-1/heartbeats").with(jwt().jwt(token -> token.subject("agent-2"))));

        verify(heartbeats, never()).record(any());
    }
}