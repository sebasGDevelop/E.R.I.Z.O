package dev.erizo.firewall.infrastructure.remote;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyStore;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.tls.HandshakeCertificates;
import okhttp3.tls.HeldCertificate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TrustStoresTest {

    private static final char[] PASSWORD = "truststore-test".toCharArray();

    private final MockWebServer server = new MockWebServer();
    private HeldCertificate authority;

    @TempDir
    private Path folder;

    @BeforeEach
    void startHttpsServer() throws IOException {
        authority = new HeldCertificate.Builder().certificateAuthority(0).build();
        HeldCertificate localhost = new HeldCertificate.Builder()
                .addSubjectAlternativeName(InetAddress.getByName("localhost").getCanonicalHostName())
                .addSubjectAlternativeName("localhost")
                .signedBy(authority)
                .build();
        HandshakeCertificates serverCertificates = new HandshakeCertificates.Builder()
                .heldCertificate(localhost, authority.certificate())
                .build();
        server.useHttps(serverCertificates.sslSocketFactory(), false);
        server.enqueue(new MockResponse().setBody("{\"status\":\"up\"}"));
        server.start();
    }

    @AfterEach
    void stop() throws IOException {
        server.close();
    }

    private Path trustStoreWithTheAuthority() throws Exception {
        KeyStore store = KeyStore.getInstance("PKCS12");
        store.load(null, PASSWORD);
        store.setCertificateEntry("dev-ca", authority.certificate());
        Path file = folder.resolve("truststore.p12");
        try (OutputStream out = Files.newOutputStream(file)) {
            store.store(out, PASSWORD);
        }
        return file;
    }

    private String baseUrl() {
        return "https://localhost:" + server.getPort() + "/api/v1";
    }

    @Test
    void trusting_certificateSignedByTheStoredAuthority_isAccepted() throws Exception {
        ApiClient api = new ApiClient(baseUrl(), TrustStores.trusting(trustStoreWithTheAuthority(), PASSWORD));

        assertThat(api.get("status").path("status").asText()).isEqualTo("up");
    }

    @Test
    void systemDefault_certificateFromAnUnknownAuthority_isRefused() {
        ApiClient api = new ApiClient(baseUrl(), TrustStores.systemDefault());

        assertThatThrownBy(() -> api.get("status")).isInstanceOf(ApiUnavailableException.class);
    }

    @Test
    void trusting_missingFile_explainsWhichTruststore() {
        Path missing = folder.resolve("missing.p12");

        assertThatThrownBy(() -> TrustStores.trusting(missing, PASSWORD)).hasMessageContaining("missing.p12");
    }
}
