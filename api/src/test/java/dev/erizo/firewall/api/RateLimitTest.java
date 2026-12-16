package dev.erizo.firewall.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest(properties = "erizo.daily-challenge.secret=test-secret")
@AutoConfigureMockMvc
@DirtiesContext
class RateLimitTest {

    private static final String PASSWORD = "rate-limit-password";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    private String agentId;
    private String token;

    @BeforeEach
    void logIn() throws Exception {
        String alias = "Agent " + UUID.randomUUID().toString().substring(0, 8);
        mvc.perform(post("/api/v1/agents").contentType(MediaType.APPLICATION_JSON)
                .content("{\"alias\":\"" + alias + "\",\"password\":\"" + PASSWORD + "\"}"));
        JsonNode tokens = json.readTree(mvc.perform(post("/api/v1/sessions").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"alias\":\"" + alias + "\",\"password\":\"" + PASSWORD + "\"}"))
                .andReturn().getResponse().getContentAsString());
        agentId = tokens.get("agentId").asText();
        token = "Bearer " + tokens.get("accessToken").asText();
    }

    private ResultActions heartbeat() throws Exception {
        return mvc.perform(post("/api/v1/agents/" + agentId + "/heartbeats").header("Authorization", token));
    }

    private ResultActions submitMatch() throws Exception {
        String match = """
                {"agentId":"%s","mapId":"treehouse-grove","seed":0,"mode":"standard",
                 "wavesCleared":0,"nodeIntegrity":0,"clientScore":0,"commands":[]}
                """.formatted(agentId);
        return mvc.perform(post("/api/v1/matches").header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON).content(match));
    }

    @Test
    void heartbeat_twoInAMinute_areRecorded() throws Exception {
        heartbeat().andExpect(status().isNoContent());

        heartbeat().andExpect(status().isNoContent());
    }

    @Test
    void heartbeat_thirdInAMinute_isTooManyRequestsProblem() throws Exception {
        heartbeat();
        heartbeat();

        heartbeat()
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists("Retry-After"))
                .andExpect(jsonPath("$.type").value("/problems/too-many-requests"));
    }

    @Test
    void submitMatch_eleventhInAnHour_isTooManyRequests() throws Exception {
        for (int match = 0; match < 10; match++) {
            submitMatch().andExpect(status().isCreated());
        }

        submitMatch().andExpect(status().isTooManyRequests());
    }
}
