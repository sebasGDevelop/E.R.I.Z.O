package dev.erizo.firewall.client;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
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
                .isEqualTo(new ApiSettings(ApiSettings.DEFAULT_API_URL, Optional.empty(), Optional.empty(), Optional.empty()));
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

    @Test
    void from_truststoreInTheEnvironment_readsItsPathAndPassword() {
        ApiSettings settings = ApiSettings.from(new Properties(),
                Map.of("ERIZO_TRUSTSTORE", "certs/truststore.p12", "ERIZO_TRUSTSTORE_PASSWORD", "from-env"));

        assertThat(settings).extracting(ApiSettings::trustStore, ApiSettings::trustStorePassword)
                .containsExactly(Optional.of(Path.of("certs/truststore.p12")), Optional.of("from-env"));
    }

    @Test
    void from_truststorePasswordAsSystemProperty_isIgnored() {
        Properties properties = properties("ERIZO_TRUSTSTORE_PASSWORD", "not-from-env");

        assertThat(ApiSettings.from(properties, Map.of()).trustStorePassword()).isEmpty();
    }
}