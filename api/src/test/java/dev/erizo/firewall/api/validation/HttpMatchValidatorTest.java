package dev.erizo.firewall.api.validation;

import static org.assertj.core.api.Assertions.assertThat;

import dev.erizo.firewall.application.MatchVerdict;
import dev.erizo.firewall.community.MatchMode;
import dev.erizo.firewall.community.MatchRecord;
import dev.erizo.firewall.community.MatchStatus;
import dev.erizo.firewall.community.RecordedCommand;
import dev.erizo.firewall.defense.TowerKind;
import dev.erizo.firewall.shared.GridPosition;
import dev.erizo.firewall.shared.Seed;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyStore;
import java.security.cert.Certificate;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.TimeUnit;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import okhttp3.tls.HandshakeCertificates;
import okhttp3.tls.HeldCertificate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class HttpMatchValidatorTest {

    private static final char[] PASSWORD = "validator-client-test".toCharArray();
    private static final MatchRecord MATCH = new MatchRecord("match-1", "agent-1", "treehouse-grove", new Seed(0),
            MatchMode.STANDARD, LocalDate.parse("2026-12-09"), 8, 18, 5932, MatchStatus.PENDING_VALIDATION,
            List.of(RecordedCommand.placeTower(0, TowerKind.SPIKE_WALL, new GridPosition(2, 0))));

    private final HeldCertificate authority = new HeldCertificate.Builder().certificateAuthority(0).build();
    private final HeldCertificate apiClient = new HeldCertificate.Builder().commonName("api").signedBy(authority).build();
    private final MockWebServer validator = new MockWebServer();

    @TempDir
    private Path folder;

    @BeforeEach
    void startValidatorRequiringClientCertificates() throws IOException {
        HeldCertificate localhost = new HeldCertificate.Builder()
                .addSubjectAlternativeName("localhost").signedBy(authority).build();
        HandshakeCertificates serverSide = new HandshakeCertificates.Builder()
                .heldCertificate(localhost, authority.certificate())
                .addTrustedCertificate(authority.certificate())
                .build();
        validator.useHttps(serverSide.sslSocketFactory(), false);
        validator.requireClientAuth();
        validator.start();
    }

    @AfterEach
    void stop() throws IOException {
        validator.close();
    }

    private HttpMatchValidator client() throws Exception {
        KeyStore keys = KeyStore.getInstance("PKCS12");
        keys.load(null, PASSWORD);
        keys.setKeyEntry("api", apiClient.keyPair().getPrivate(), PASSWORD,
                new Certificate[] {apiClient.certificate(), authority.certificate()});
        KeyStore trusted = KeyStore.getInstance("PKCS12");
        trusted.load(null, PASSWORD);
        trusted.setCertificateEntry("dev-ca", authority.certificate());
        Path keyStore = write(keys, "api-client.p12");
        Path trustStore = write(trusted, "truststore.p12");
        String url = "https://localhost:" + validator.getPort();
        return new HttpMatchValidator(ValidatorClientConfiguration.restClient(url,
                ValidatorClientConfiguration.mutualTls(keyStore, PASSWORD, trustStore, PASSWORD)));
    }

    private Path write(KeyStore store, String name) throws Exception {
        Path file = folder.resolve(name);
        try (OutputStream out = Files.newOutputStream(file)) {
            store.store(out, PASSWORD);
        }
        return file;
    }

    private void answer(String body) {
        validator.enqueue(new MockResponse().setHeader("Content-Type", "application/json").setBody(body));
    }

    @Test
    void validate_overMutualTls_readsTheVerdict() throws Exception {
        answer("{\"valid\":false,\"serverScore\":5100,\"reason\":\"The replay scored 5100, not the claimed 5932\"}");

        assertThat(client().validate(MATCH, "version-1", 1.0))
                .contains(new MatchVerdict(false, 5100, "The replay scored 5100, not the claimed 5932"));
    }

    @Test
    void validate_sendsTheLevelSeedVersionAndCommands() throws Exception {
        answer("{\"valid\":true,\"serverScore\":5932}");

        client().validate(MATCH, "version-1", 1.0);

        RecordedRequest sent = validator.takeRequest(5, TimeUnit.SECONDS);
        assertThat(sent.getBody().readUtf8()).contains("\"mapId\":\"treehouse-grove\"", "\"seed\":0",
                "\"waveSetVersion\":\"version-1\"", "\"clientScore\":5932", "\"type\":\"PLACE_TOWER\"");
    }

    @Test
    void validate_validatorDown_leavesTheMatchPending() throws Exception {
        HttpMatchValidator client = client();
        validator.shutdown();

        assertThat(client.validate(MATCH, "version-1", 1.0)).isEmpty();
    }
}
