package dev.erizo.firewall.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "erizo.daily-challenge.secret=test-secret")
@AutoConfigureMockMvc
@DirtiesContext
class SeededApiTest {

    private static final String PASSWORD = "seeded-test-password";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    private JsonNode read(String path) throws Exception {
        return json.readTree(mvc.perform(get(path)).andReturn().getResponse().getContentAsString());
    }

    private String registerAgent(String alias) throws Exception {
        String body = mvc.perform(post("/api/v1/agents").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"alias\":\"" + alias + "\",\"group\":\"potato-patch\",\"password\":\"" + PASSWORD + "\"}"))
                .andReturn().getResponse().getContentAsString();
        return json.readTree(body).get("id").asText();
    }

    private String accessToken(String alias) throws Exception {
        String body = mvc.perform(post("/api/v1/sessions").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"alias\":\"" + alias + "\",\"password\":\"" + PASSWORD + "\"}"))
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + json.readTree(body).get("accessToken").asText();
    }

    private String todaysDailyMatch(String agentId) throws Exception {
        JsonNode challenge = read("/api/v1/daily-challenges/" + LocalDate.now(ZoneOffset.UTC));
        return """
                {"agentId":"%s","mapId":"%s","seed":%d,"mode":"daily",
                 "wavesCleared":8,"nodeIntegrity":12,"clientScore":6100,"commands":[]}
                """.formatted(agentId, challenge.get("mapId").asText(), challenge.get("seed").asLong());
    }

    @Test
    void maps_servesTheThreeSeededLevelsEasiestFirst() throws Exception {
        mvc.perform(get("/api/v1/maps"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.content[0].id").value("treehouse-grove"))
                .andExpect(jsonPath("$.content[1].id").value("root-cellar"))
                .andExpect(jsonPath("$.content[2].id").value("canopy-uplink"));
    }

    @Test
    void map_servesTheSeededTilesAndProps() throws Exception {
        mvc.perform(get("/api/v1/maps/root-cellar"))
                .andExpect(jsonPath("$.rows.length()").value(8))
                .andExpect(jsonPath("$.startingBits").value(120))
                .andExpect(jsonPath("$.props").isArray());
    }

    @Test
    void waves_servesTheEightSeededWaves() throws Exception {
        mvc.perform(get("/api/v1/maps/canopy-uplink/waves"))
                .andExpect(jsonPath("$.totalElements").value(8))
                .andExpect(jsonPath("$.content[0].number").value(1));
    }

    @Test
    void weeklyBoard_ranksTheSeededTrainingAgents() throws Exception {
        mvc.perform(get("/api/v1/leaderboards/weekly/entries").param("map", "treehouse-grove").param("size", "3"))
                .andExpect(jsonPath("$.totalElements").value(11))
                .andExpect(jsonPath("$.content[0].alias").value("Agent Spinelock"))
                .andExpect(jsonPath("$.content[0].trainingAgent").value(true));
    }

    @Test
    void dailyMatch_secondOnTheSameDay_isAConflictFromTheDatabase() throws Exception {
        String agentId = registerAgent("Agent Daily Yam");
        String daily = todaysDailyMatch(agentId);
        String token = accessToken("Agent Daily Yam");
        mvc.perform(post("/api/v1/matches").header("Authorization", token).contentType(MediaType.APPLICATION_JSON).content(daily))
                .andExpect(status().isCreated());

        mvc.perform(post("/api/v1/matches").header("Authorization", token).contentType(MediaType.APPLICATION_JSON).content(daily))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("/problems/duplicate-daily-match"));
    }

    @Test
    void agent_registeredAgent_isServedWithItsProfile() throws Exception {
        String agentId = registerAgent("Agent Profile Taro");

        mvc.perform(get("/api/v1/agents/" + agentId + "/profile").header("Authorization", accessToken("Agent Profile Taro")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.matches").value(0));
    }
}
