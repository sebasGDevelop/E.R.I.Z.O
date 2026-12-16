package dev.erizo.firewall.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.erizo.firewall.application.MatchValidator;
import dev.erizo.firewall.application.MatchVerdict;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest(properties = "erizo.daily-challenge.secret=test-secret")
@AutoConfigureMockMvc
@DirtiesContext
class AntiCheatTest {

    private static final String PASSWORD = "anti-cheat-password";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    @MockitoBean
    private MatchValidator validator;

    private String agentId;
    private String token;

    @BeforeEach
    void logIn() throws Exception {
        String alias = "Agent Fair " + System.nanoTime() % 100000;
        mvc.perform(post("/api/v1/agents").contentType(MediaType.APPLICATION_JSON)
                .content("{\"alias\":\"" + alias + "\",\"password\":\"" + PASSWORD + "\"}"));
        String tokens = mvc.perform(post("/api/v1/sessions").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"alias\":\"" + alias + "\",\"password\":\"" + PASSWORD + "\"}"))
                .andReturn().getResponse().getContentAsString();
        agentId = json.readTree(tokens).get("agentId").asText();
        token = "Bearer " + json.readTree(tokens).get("accessToken").asText();
    }

    private ResultActions submit(long clientScore) throws Exception {
        String match = """
                {"agentId":"%s","mapId":"treehouse-grove","seed":0,"mode":"standard",
                 "wavesCleared":8,"nodeIntegrity":20,"clientScore":%d,"commands":[]}
                """.formatted(agentId, clientScore);
        return mvc.perform(post("/api/v1/matches").header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON).content(match));
    }

    @Test
    void submit_replayAgrees_isStoredAsValidated() throws Exception {
        given(validator.validate(any(), anyString(), anyDouble())).willReturn(Optional.of(new MatchVerdict(true, 4100, null)));

        submit(4100).andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("validated"));
    }

    @Test
    void submit_tamperedScore_isUnprocessableProblem() throws Exception {
        given(validator.validate(any(), anyString(), anyDouble()))
                .willReturn(Optional.of(new MatchVerdict(false, 4100, "The replay scored 4100, not the claimed 99999")));

        submit(99999)
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.type").value("/problems/match-rejected"))
                .andExpect(jsonPath("$.detail").value("The replay scored 4100, not the claimed 99999"));
    }
}
