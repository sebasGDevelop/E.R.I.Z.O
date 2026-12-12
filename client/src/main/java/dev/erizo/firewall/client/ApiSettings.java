package dev.erizo.firewall.client;

import java.util.Map;
import java.util.Optional;
import java.util.Properties;

/**
 * Where the game finds the API and which agent plays. A system property wins over the environment variable;
 * without an agent id the game keeps the player's matches and leaderboard on this device.
 */
public record ApiSettings(String apiUrl, Optional<String> agentId) {

    public static final String DEFAULT_API_URL = "http://localhost:8080/api/v1";
    static final String API_URL_PROPERTY = "erizo.api.url";
    static final String API_URL_VARIABLE = "ERIZO_API_URL";
    static final String AGENT_ID_PROPERTY = "erizo.agent.id";
    static final String AGENT_ID_VARIABLE = "ERIZO_AGENT_ID";

    /** The settings of this run, read from the JVM's system properties and environment. */
    public static ApiSettings fromSystem() {
        return from(System.getProperties(), System.getenv());
    }

    /** The settings found in the given properties and environment. */
    public static ApiSettings from(Properties properties, Map<String, String> environment) {
        String apiUrl = setting(properties, environment, API_URL_PROPERTY, API_URL_VARIABLE).orElse(DEFAULT_API_URL);
        return new ApiSettings(apiUrl, setting(properties, environment, AGENT_ID_PROPERTY, AGENT_ID_VARIABLE));
    }

    private static Optional<String> setting(
            Properties properties, Map<String, String> environment, String property, String variable) {
        return Optional.ofNullable(properties.getProperty(property))
                .or(() -> Optional.ofNullable(environment.get(variable)))
                .map(String::trim)
                .filter(value -> !value.isEmpty());
    }
}
