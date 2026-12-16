package dev.erizo.firewall.content;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;

/** A fingerprint of a level's waves, equal on two machines only when they hold exactly the same waves. */
public final class WaveSetVersion {

    private WaveSetVersion() {
    }

    /** The SHA-256 fingerprint of the waves, in hex. */
    public static String of(List<WaveDefinition> waves) {
        StringBuilder canonical = new StringBuilder();
        for (WaveDefinition wave : waves) {
            canonical.append(wave.number()).append(':');
            for (WaveGroupDefinition group : wave.groups()) {
                canonical.append(group.enemyType()).append(',').append(group.count()).append(',')
                        .append(group.intervalTicks()).append(',').append(group.delayTicks()).append(';');
            }
            canonical.append('|');
        }
        return HexFormat.of().formatHex(sha256(canonical.toString()));
    }

    private static byte[] sha256(String text) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException missing) {
            throw new IllegalStateException("SHA-256 is not available", missing);
        }
    }
}
