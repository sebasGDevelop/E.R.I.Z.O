package dev.erizo.firewall.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.erizo.firewall.api.security.JwtConfiguration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest(properties = {"erizo.daily-challenge.secret=test-secret",
        "erizo.jwt.secret=a-test-signing-secret-of-at-least-32-bytes"})
@AutoConfigureMockMvc
@DirtiesContext
class SessionFlowTest {

    private static final String PASSWORD = "session-test-password";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    @Autowired
    private JwtEncoder jwtEncoder;

    private String register() throws Exception {
        String alias = "Agent " + UUID.randomUUID().toString().substring(0, 8);
        mvc.perform(post("/api/v1/agents").contentType(MediaType.APPLICATION_JSON)
                .content("{\"alias\":\"" + alias + "\",\"password\":\"" + PASSWORD + "\"}"));
        return alias;
    }

    private ResultActions login(String alias, String password) throws Exception {
        return mvc.perform(post("/api/v1/sessions").contentType(MediaType.APPLICATION_JSON)
                .content("{\"alias\":\"" + alias + "\",\"password\":\"" + password + "\"}"));
    }

    private JsonNode tokens(ResultActions answer) throws Exception {
        return json.readTree(answer.andReturn().getResponse().getContentAsString());
    }

    private ResultActions refresh(String refreshToken) throws Exception {
        return mvc.perform(post("/api/v1/sessions/refresh").contentType(MediaType.APPLICATION_JSON)
                .content("{\"refreshToken\":\"" + refreshToken + "\"}"));
    }

    private ResultActions profile(String agentId, String accessToken) throws Exception {
        return mvc.perform(get("/api/v1/agents/" + agentId + "/profile")
                .header("Authorization", "Bearer " + accessToken));
    }

    private String token(String agentId, String issuer, String audience, Instant expiresAt) {
        JwtClaimsSet claims = JwtClaimsSet.builder().issuer(issuer).audience(List.of(audience)).subject(agentId)
                .issuedAt(expiresAt.minusSeconds(900)).expiresAt(expiresAt).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();
    }

    @Test
    void login_rightPassword_issuesAFifteenMinuteAccessToken() throws Exception {
        login(register(), PASSWORD)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.expiresIn").value(900))
                .andExpect(jsonPath("$.refreshToken").isNotEmpty());
    }

    @Test
    void login_wrongPassword_isUnauthorizedProblem() throws Exception {
        login(register(), "not-the-password")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.type").value("/problems/unauthorized"));
    }

    @Test
    void accessToken_opensTheAgentsProfile() throws Exception {
        JsonNode issued = tokens(login(register(), PASSWORD));

        profile(issued.get("agentId").asText(), issued.get("accessToken").asText()).andExpect(status().isOk());
    }

    @Test
    void refresh_issuesANewRefreshToken() throws Exception {
        JsonNode issued = tokens(login(register(), PASSWORD));

        JsonNode renewed = tokens(refresh(issued.get("refreshToken").asText()).andExpect(status().isCreated()));

        assertThat(renewed.get("refreshToken").asText()).isNotEqualTo(issued.get("refreshToken").asText());
    }

    @Test
    void refresh_reusingAUsedToken_isUnauthorizedAndEndsTheNewSessionToo() throws Exception {
        JsonNode issued = tokens(login(register(), PASSWORD));
        JsonNode renewed = tokens(refresh(issued.get("refreshToken").asText()));

        refresh(issued.get("refreshToken").asText()).andExpect(status().isUnauthorized());

        refresh(renewed.get("refreshToken").asText()).andExpect(status().isUnauthorized());
    }

    @Test
    void expiredAccessToken_isUnauthorized() throws Exception {
        String agentId = tokens(login(register(), PASSWORD)).get("agentId").asText();
        String expired = token(agentId, JwtConfiguration.ISSUER, JwtConfiguration.AUDIENCE,
                Instant.now().minusSeconds(600));

        profile(agentId, expired).andExpect(status().isUnauthorized());
    }

    @Test
    void accessTokenForAnotherAudience_isUnauthorized() throws Exception {
        String agentId = tokens(login(register(), PASSWORD)).get("agentId").asText();
        String foreign = token(agentId, JwtConfiguration.ISSUER, "another-game", Instant.now().plusSeconds(600));

        profile(agentId, foreign).andExpect(status().isUnauthorized());
    }

    @Test
    void accessTokenFromAnotherIssuer_isUnauthorized() throws Exception {
        String agentId = tokens(login(register(), PASSWORD)).get("agentId").asText();
        String foreign = token(agentId, "someone-else", JwtConfiguration.AUDIENCE, Instant.now().plusSeconds(600));

        profile(agentId, foreign).andExpect(status().isUnauthorized());
    }
}
