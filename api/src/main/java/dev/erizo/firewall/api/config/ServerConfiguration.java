package dev.erizo.firewall.api.config;

import dev.erizo.firewall.application.IdGenerator;
import dev.erizo.firewall.community.DailyChallengeProvider;
import java.security.SecureRandom;
import java.time.Clock;
import java.util.HexFormat;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** The server's clock, id source and daily challenge secret. */
@Configuration
public class ServerConfiguration {

    private static final Logger LOG = LoggerFactory.getLogger(ServerConfiguration.class);
    private static final int GENERATED_SECRET_BYTES = 32;

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    IdGenerator idGenerator() {
        return () -> UUID.randomUUID().toString();
    }

    @Bean
    DailyChallengeProvider dailyChallengeProvider(@Value("${erizo.daily-challenge.secret:}") String secret) {
        if (!secret.isBlank()) {
            return new DailyChallengeProvider(secret);
        }
        LOG.warn("DAILY_CHALLENGE_SECRET is not set; daily challenges use a random secret until the server restarts");
        byte[] generated = new byte[GENERATED_SECRET_BYTES];
        new SecureRandom().nextBytes(generated);
        return new DailyChallengeProvider(HexFormat.of().formatHex(generated));
    }
}
