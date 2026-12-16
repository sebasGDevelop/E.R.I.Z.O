package dev.erizo.firewall.api.validation;

import dev.erizo.firewall.application.MatchValidator;
import java.io.IOException;
import java.io.InputStream;
import java.net.http.HttpClient;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.time.Duration;
import java.util.Optional;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/** Connects to the match validator over mutual TLS with the API's client certificate and the dev truststore. */
@Configuration
public class ValidatorClientConfiguration {

    private static final Logger LOG = LoggerFactory.getLogger(ValidatorClientConfiguration.class);
    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(2);
    private static final Duration READ_TIMEOUT = Duration.ofSeconds(10);

    @Bean
    MatchValidator matchValidator(
            @Value("${erizo.validator.url}") String url,
            @Value("${erizo.validator.key-store:}") String keyStore,
            @Value("${erizo.validator.key-store-password:}") String keyStorePassword,
            @Value("${erizo.validator.trust-store:}") String trustStore,
            @Value("${erizo.validator.trust-store-password:}") String trustStorePassword) {
        if (keyStore.isBlank() || trustStore.isBlank()) {
            LOG.warn("VALIDATOR_CLIENT_KEYSTORE or ERIZO_TRUSTSTORE is not set; matches stay pending validation");
            return (match, waveSetVersion, scoreMultiplier) -> Optional.empty();
        }
        SSLContext tls = mutualTls(Path.of(keyStore), keyStorePassword.toCharArray(),
                Path.of(trustStore), trustStorePassword.toCharArray());
        return new HttpMatchValidator(restClient(url, tls));
    }

    /** A REST client for the validator at the URL that speaks TLS through the given context. */
    public static RestClient restClient(String url, SSLContext tls) {
        HttpClient http = HttpClient.newBuilder().sslContext(tls).connectTimeout(CONNECT_TIMEOUT).build();
        JdkClientHttpRequestFactory requests = new JdkClientHttpRequestFactory(http);
        requests.setReadTimeout(READ_TIMEOUT);
        return RestClient.builder().baseUrl(url).requestFactory(requests).build();
    }

    /** A TLS context that presents the client certificate in the key store and trusts the truststore. */
    public static SSLContext mutualTls(Path keyStore, char[] keyStorePassword, Path trustStore,
            char[] trustStorePassword) {
        try {
            KeyManagerFactory keys = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
            keys.init(load(keyStore, keyStorePassword), keyStorePassword);
            TrustManagerFactory trust = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
            trust.init(load(trustStore, trustStorePassword));
            SSLContext context = SSLContext.getInstance("TLS");
            context.init(keys.getKeyManagers(), trust.getTrustManagers(), null);
            return context;
        } catch (IOException | GeneralSecurityException unreadable) {
            throw new IllegalStateException("The match validator client certificates cannot be read", unreadable);
        }
    }

    private static KeyStore load(Path file, char[] password) throws IOException, GeneralSecurityException {
        KeyStore store = KeyStore.getInstance("PKCS12");
        try (InputStream in = Files.newInputStream(file)) {
            store.load(in, password);
        }
        return store;
    }
}
