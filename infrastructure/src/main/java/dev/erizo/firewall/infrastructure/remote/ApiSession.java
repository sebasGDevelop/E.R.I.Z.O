package dev.erizo.firewall.infrastructure.remote;

import com.fasterxml.jackson.databind.JsonNode;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;

/** An agent logged in to the API: hands out a current access token, refreshing or logging in again when needed. */
public final class ApiSession {

    private static final Duration RENEW_MARGIN = Duration.ofSeconds(30);

    private final ApiClient api;
    private final String alias;
    private final String password;
    private final Clock clock;
    private String agentId;
    private String accessToken;
    private String refreshToken;
    private Instant renewAt;

    private ApiSession(ApiClient api, String alias, String password, Clock clock) {
        this.api = api;
        this.alias = alias;
        this.password = password;
        this.clock = clock;
    }

    /** Logs the agent in, failing with the API's problem when the alias or password is wrong. */
    public static ApiSession login(ApiClient api, String alias, String password, Clock clock) {
        ApiSession session = new ApiSession(api, alias, password, clock);
        session.logIn();
        return session;
    }

    /** The agent this session belongs to. */
    public String agentId() {
        return agentId;
    }

    /** An access token that is valid now, renewed shortly before it expires. */
    public synchronized String accessToken() {
        if (!clock.instant().isBefore(renewAt)) {
            renew();
        }
        return accessToken;
    }

    private void renew() {
        try {
            take(api.post("sessions/refresh", Map.of("refreshToken", refreshToken), Map.of()));
        } catch (ApiProblemException refused) {
            logIn();
        }
    }

    private void logIn() {
        take(api.post("sessions", Map.of("alias", alias, "password", password), Map.of()));
    }

    private void take(JsonNode tokens) {
        agentId = tokens.path("agentId").asText();
        accessToken = tokens.path("accessToken").asText();
        refreshToken = tokens.path("refreshToken").asText();
        renewAt = clock.instant().plusSeconds(tokens.path("expiresIn").asLong()).minus(RENEW_MARGIN);
    }
}
