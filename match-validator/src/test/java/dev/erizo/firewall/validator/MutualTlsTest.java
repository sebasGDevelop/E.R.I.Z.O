package dev.erizo.firewall.validator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.erizo.firewall.content.WaveSetVersion;
import dev.erizo.firewall.infrastructure.content.JsonContentSource;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import javax.net.ssl.SSLContext;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class MutualTlsTest {

    private static final TestPki PKI = new TestPki();
    private static final String VERSION = WaveSetVersion.of(new JsonContentSource().loadWaves("treehouse-grove"));

    @LocalServerPort
    private int port;

    @DynamicPropertySource
    static void certificates(DynamicPropertyRegistry registry) {
        registry.add("server.ssl.key-store", () -> uncheckedPath(true));
        registry.add("server.ssl.key-store-password", PKI::password);
        registry.add("server.ssl.trust-store", () -> uncheckedPath(false));
        registry.add("server.ssl.trust-store-password", PKI::password);
    }

    private static String uncheckedPath(boolean keyStore) {
        try {
            return (keyStore ? PKI.serverKeyStore() : PKI.trustStore()).toString();
        } catch (Exception failed) {
            throw new IllegalStateException(failed);
        }
    }

    private HttpResponse<String> validate(SSLContext tls) throws Exception {
        HttpClient client = HttpClient.newBuilder().sslContext(tls).connectTimeout(Duration.ofSeconds(2)).build();
        String body = """
                {"mapId":"treehouse-grove","seed":0,"mode":"STANDARD","waveSetVersion":"%s",
                 "scoreMultiplier":1.0,"clientScore":0,"commands":[]}
                """.formatted(VERSION);
        HttpRequest request = HttpRequest.newBuilder(URI.create("https://localhost:" + port + "/api/v1/validations"))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(10))
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void validate_clientWithTrustedCertificate_isAnswered() throws Exception {
        assertThat(validate(PKI.clientWithCertificate()).statusCode()).isEqualTo(200);
    }

    @Test
    void validate_clientWithoutCertificate_isRefusedDuringTheHandshake() {
        assertThatThrownBy(() -> validate(PKI.clientWithoutCertificate())).isInstanceOf(IOException.class);
    }

    @Test
    void validate_clientWithCertificateFromAnotherAuthority_isRefused() {
        assertThatThrownBy(() -> validate(PKI.clientWithStrangerCertificate())).isInstanceOf(IOException.class);
    }
}
