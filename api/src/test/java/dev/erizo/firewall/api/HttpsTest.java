package dev.erizo.firewall.api;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "erizo.daily-challenge.secret=test-secret")
@DirtiesContext
class HttpsTest {

    private static final int REFUSED = -1;
    private static final TestCertificates CERTIFICATES = TestCertificates.create();

    @LocalServerPort
    private int port;

    @DynamicPropertySource
    static void serverCertificate(DynamicPropertyRegistry registry) {
        registry.add("server.ssl.key-store", () -> CERTIFICATES.keyStore().toString());
        registry.add("server.ssl.key-store-password", CERTIFICATES::password);
    }

    private HttpResponse<String> get(String scheme, String path) throws Exception {
        HttpClient client = HttpClient.newBuilder()
                .sslContext(CERTIFICATES.trustingContext())
                .connectTimeout(Duration.ofSeconds(2))
                .build();
        HttpRequest request = HttpRequest.newBuilder(URI.create(scheme + "://localhost:" + port + path))
                .timeout(Duration.ofSeconds(5))
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void https_withTrustedCertificate_servesTheLevels() throws Exception {
        assertThat(get("https", "/api/v1/maps").statusCode()).isEqualTo(200);
    }

    @Test
    void https_answer_carriesHstsAndTheSecurityHeaders() throws Exception {
        HttpResponse<String> response = get("https", "/api/v1/maps");

        assertThat(response.headers().map()).containsKeys("strict-transport-security", "content-security-policy",
                "x-content-type-options", "x-frame-options", "referrer-policy");
    }

    private int plainHttpStatus() throws Exception {
        try {
            return get("http", "/api/v1/maps").statusCode();
        } catch (IOException refused) {
            return REFUSED;
        }
    }

    @Test
    void http_onTheSamePort_neverServesTheLevels() throws Exception {
        assertThat(plainHttpStatus()).isIn(REFUSED, 400);
    }
}
