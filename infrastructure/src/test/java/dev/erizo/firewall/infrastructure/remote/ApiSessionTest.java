package dev.erizo.firewall.infrastructure.remote;

import static dev.erizo.firewall.infrastructure.remote.ApiStub.json;
import static dev.erizo.firewall.infrastructure.remote.ApiStub.problem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class ApiSessionTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-09T10:00:00Z"), ZoneOffset.UTC);

    private final ApiStub api = new ApiStub();

    private static String tokens(String access, long expiresIn) {
        return "{\"agentId\":\"agent-1\",\"accessToken\":\"" + access + "\",\"refreshToken\":\"refresh-" + access
                + "\",\"expiresIn\":" + expiresIn + "}";
    }

    @AfterEach
    void stop() throws IOException {
        api.close();
    }

    @Test
    void login_rightPassword_knowsTheAgent() {
        api.answer("sessions", json(201, tokens("first", 900)));

        assertThat(ApiSession.login(api.client(), "Agent Truffle", "secret-pass", CLOCK).agentId())
                .isEqualTo("agent-1");
    }

    @Test
    void login_wrongPassword_failsWithTheProblem() {
        api.answer("sessions", problem(401, "unauthorized", "Unknown alias or wrong password"));

        assertThatThrownBy(() -> ApiSession.login(api.client(), "Agent Truffle", "wrong-pass", CLOCK))
                .isInstanceOf(ApiProblemException.class);
    }

    @Test
    void accessToken_sentAsBearerOnAuthenticatedRequests() {
        api.answer("sessions", json(201, tokens("first", 900))).answer("agents/agent-1/profile", "{}");
        ApiSession session = ApiSession.login(api.client(), "Agent Truffle", "secret-pass", CLOCK);
        api.takeRequest();

        api.client().withAccessToken(session::accessToken).get("agents/agent-1/profile");

        assertThat(api.takeRequest().getHeader("Authorization")).isEqualTo("Bearer first");
    }

    @Test
    void accessToken_aboutToExpire_isRefreshed() {
        api.answer("sessions", json(201, tokens("first", 0))).answer("sessions/refresh", json(201, tokens("second", 900)));
        ApiSession session = ApiSession.login(api.client(), "Agent Truffle", "secret-pass", CLOCK);

        assertThat(session.accessToken()).isEqualTo("second");
    }

    @Test
    void accessToken_refreshRefused_logsInAgain() {
        api.answer("sessions", json(201, tokens("first", 0)))
                .answer("sessions/refresh", problem(401, "unauthorized", "used"));
        ApiSession session = ApiSession.login(api.client(), "Agent Truffle", "secret-pass", CLOCK);

        assertThat(session.accessToken()).isEqualTo("first");
    }
}
