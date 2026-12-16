package dev.erizo.firewall.api.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class TokenBucketTest {

    private static final Instant START = Instant.parse("2026-12-09T10:00:00Z");

    private static TokenBucket emptiedBucket() {
        TokenBucket bucket = new TokenBucket(2, Duration.ofMinutes(1), START);
        bucket.tryTake(START);
        bucket.tryTake(START);
        return bucket;
    }

    @Test
    void tryTake_withinCapacity_isAllowed() {
        TokenBucket bucket = new TokenBucket(2, Duration.ofMinutes(1), START);

        assertThat(bucket.tryTake(START) && bucket.tryTake(START)).isTrue();
    }

    @Test
    void tryTake_beyondCapacity_isRefused() {
        assertThat(emptiedBucket().tryTake(START.plusSeconds(1))).isFalse();
    }

    @Test
    void tryTake_afterHalfTheWindow_hasOneTokenAgain() {
        assertThat(emptiedBucket().tryTake(START.plusSeconds(30))).isTrue();
    }

    @Test
    void untilNextToken_emptyBucket_isTheTimeOneTokenTakesToRefill() {
        assertThat(emptiedBucket().untilNextToken(START)).isEqualTo(Duration.ofSeconds(30));
    }
}
