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
                .isEqualTo(new ApiSettings(ApiSettings.DEFAULT_API_URL, Optional.empty(), Optional.empty(), Optional.empty(),
                        Optional.empty()));
    }

    @Test
    void from_environment_readsTheApiUrl() {
        ApiSettings settings = ApiSettings.from(new Properties(), Map.of("ERIZO_API_URL", "https://farm.example/api/v1"));

        assertThat(settings.apiUrl()).isEqualTo("https://farm.example/api/v1");
    }

    @Test
    void from_propertyAndEnvironment_preferTheProperty() {
        ApiSettings settings = ApiSettings.from(properties("erizo.agent.alias", "Agent Yam"),
                Map.of("ERIZO_AGENT_ALIAS", "Agent Truffle"));

        assertThat(settings.agentAlias()).contains("Agent Yam");
    }

    @Test
    void from_aliasAndPasswordInTheEnvironment_logsIn() {
        ApiSettings settings = ApiSettings.from(new Properties(),
                Map.of("ERIZO_AGENT_ALIAS", "Agent Yam", "ERIZO_AGENT_PASSWORD", "from-env-only"));

        assertThat(settings.logsIn()).isTrue();
    }

    @Test
    void from_passwordAsSystemProperty_doesNotLogIn() {
        Properties properties = properties("ERIZO_AGENT_PASSWORD", "not-from-env");
        properties.setProperty("erizo.agent.alias", "Agent Yam");

        assertThat(ApiSettings.from(properties, Map.of()).logsIn()).isFalse();
    }

    @Test
    void toString_neverShowsThePasswords() {
        ApiSettings settings = ApiSettings.from(new Properties(),
                Map.of("ERIZO_AGENT_PASSWORD", "agent-secret", "ERIZO_TRUSTSTORE_PASSWORD", "store-secret"));

        assertThat(settings.toString()).doesNotContain("agent-secret", "store-secret");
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