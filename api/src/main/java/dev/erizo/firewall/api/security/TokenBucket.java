package dev.erizo.firewall.api.security;

import java.time.Duration;
import java.time.Instant;

/** A bucket of request tokens that refills its whole capacity, evenly, once per window. */
public final class TokenBucket {

    private static final double NANOS_PER_SECOND = 1_000_000_000d;
    private final int capacity;
    private final double nanosPerToken;
    private double tokens;
    private Instant refilledAt;

    public TokenBucket(int capacity, Duration window, Instant now) {
        this.capacity = capacity;
        this.nanosPerToken = (double) window.toNanos() / capacity;
        this.tokens = capacity;
        this.refilledAt = now;
    }

    /** Takes one token if there is one at the given instant. */
    public synchronized boolean tryTake(Instant now) {
        refill(now);
        if (tokens < 1) {
            return false;
        }
        tokens--;
        return true;
    }

    /** How long until the next token is available, at least one second. */
    public synchronized Duration untilNextToken(Instant now) {
        refill(now);
        long seconds = (long) Math.ceil(Math.max(0, 1 - tokens) * nanosPerToken / NANOS_PER_SECOND);
        return Duration.ofSeconds(Math.max(1, seconds));
    }

    private void refill(Instant now) {
        long elapsed = Duration.between(refilledAt, now).toNanos();
        if (elapsed > 0) {
            tokens = Math.min(capacity, tokens + elapsed / nanosPerToken);
            refilledAt = now;
        }
    }
}
