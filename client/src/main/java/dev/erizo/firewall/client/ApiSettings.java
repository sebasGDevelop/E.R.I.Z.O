package dev.erizo.firewall.client;

import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;

/**
 * Where the game finds the API, which truststore checks its certificate and which agent plays. A system property
 * wins over the environment variable; the truststore password comes only from the environment. Without an agent
 * id the game keeps the player's matches and leaderboard on this device.
 */
public record ApiSettings(String apiUrl, Optional<String> agentId, Optional<Path> trustStore,
        Optional<String> trustStorePassword) {

    public static final String DEFAULT_API_URL = "https://localhost:8443/api/v1";
    static final String API_URL_PROPERTY = "erizo.api.url";
    static final String API_URL_VARIABLE = "ERIZO_API_URL";
    static final String AGENT_ID_PROPERTY = "erizo.agent.id";
    static final String AGENT_ID_VARIABLE = "ERIZO_AGENT_ID";
    static final String TRUSTSTORE_PROPERTY = "erizo.truststore";
    static final String TRUSTSTORE_VARIABLE = "ERIZO_TRUSTSTORE";
    static final String TRUSTSTORE_PASSWORD_VARIABLE = "ERIZO_TRUSTSTORE_PASSWORD";

    /** The settings of this run, read from the JVM's system properties and environment. */
    public static ApiSettings fromSystem() {
        return from(System.getProperties(), System.getenv());
    }

    /** The settings found in the given properties and environment. */
    public static ApiSettings from(Properties properties, Map<String, String> environment) {
        String apiUrl = setting(properties, environment, API_URL_PROPERTY, API_URL_VARIABLE).orElse(DEFAULT_API_URL);
        return new ApiSettings(apiUrl,
                setting(properties, environment, AGENT_ID_PROPERTY, AGENT_ID_VARIABLE),
                setting(properties, environment, TRUSTSTORE_PROPERTY, TRUSTSTORE_VARIABLE).map(Path::of),
                setting(new Properties(), environment, TRUSTSTORE_PASSWORD_VARIABLE, TRUSTSTORE_PASSWORD_VARIABLE));
    }

    private static Optional<String> setting(
            Properties properties, Map<String, String> environment, String property, String variable) {
        return Optional.ofNullable(properties.getProperty(property))
                .or(() -> Optional.ofNullable(environment.get(variable)))
                .map(String::trim)
                .filter(value -> !value.isEmpty());
    }
}
