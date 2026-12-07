package dev.erizo.firewall.community;

import dev.erizo.firewall.shared.Seed;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.util.List;

/** Derives each day's challenge from the date and a server secret, so it is the same for everyone. */
public final class DailyChallengeProvider {

    private static final long LARGEST_EXACT_JSON_INTEGER = (1L << 53) - 1;
    private static final String HASH = "SHA-256";

    private final String secret;

    public DailyChallengeProvider(String secret) {
        if (secret == null || secret.isBlank()) {
            throw new IllegalArgumentException("The daily challenge secret is required");
        }
        this.secret = secret;
    }

    /** The challenge of the given day, played on one of the given maps. */
    public DailyChallenge challengeFor(LocalDate date, List<String> mapIds) {
        if (mapIds.isEmpty()) {
            throw new IllegalArgumentException("A daily challenge needs at least one map");
        }
        ByteBuffer hash = ByteBuffer.wrap(hashOf(date));
        Seed seed = new Seed(hash.getLong() & LARGEST_EXACT_JSON_INTEGER);
        List<String> maps = mapIds.stream().sorted().toList();
        String mapId = maps.get(Math.floorMod(hash.getInt(), maps.size()));
        WaveModifier[] modifiers = WaveModifier.values();
        WaveModifier modifier = modifiers[Math.floorMod(hash.getInt(), modifiers.length)];
        return new DailyChallenge(date, mapId, seed, modifier);
    }

    private byte[] hashOf(LocalDate date) {
        try {
            return MessageDigest.getInstance(HASH).digest((secret + ":" + date).getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException missing) {
            throw new IllegalStateException(HASH + " is required by every Java runtime", missing);
        }
    }
}
