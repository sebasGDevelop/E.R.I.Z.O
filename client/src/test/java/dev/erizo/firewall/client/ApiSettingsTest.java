package dev.erizo.firewall.client;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import org.junit.jupiter.api.Test;

class ApiSettingsTest {

    private static Properties properties(String key, String value) {
        Properties properties = new Properties();
        properties.setProperty(key, value);
        return properties;
    }

    @Test
    void from_nothingSet_usesTheLocalApiAndNoAgent() {
        assertThat(ApiSettings.from(new Properties(), Map.of()))
                .isEqualTo(new ApiSettings(ApiSettings.DEFAULT_API_URL, Optional.empty()));
    }

    @Test
    void from_environment_readsTheApiUrl() {
        ApiSettings settings = ApiSettings.from(new Properties(), Map.of("ERIZO_API_URL", "https://farm.example/api/v1"));

        assertThat(settings.apiUrl()).isEqualTo("https://farm.example/api/v1");
    }

    @Test
    void from_propertyAndEnvironment_preferTheProperty() {
        ApiSettings settings = ApiSettings.from(properties("erizo.agent.id", "agent-7"), Map.of("ERIZO_AGENT_ID", "agent-1"));

        assertThat(settings.agentId()).contains("agent-7");
    }

    @Test
    void from_blankAgentId_meansNoAgent() {
        assertThat(ApiSettings.from(new Properties(), Map.of("ERIZO_AGENT_ID", "  ")).agentId()).isEmpty();
    }
}
