package dev.erizo.firewall.client.hud;

import dev.erizo.firewall.defense.EnemyKind;
import java.util.List;
import java.util.Optional;

/** What the HUD shows at one moment: bits, integrity, wave progress, the next wave and any call offer. */
public record HudSnapshot(
        int bits,
        int nodeIntegrity,
        int waveNumber,
        int totalWaves,
        int buildTicksRemaining,
        List<EnemyKind> nextWaveEnemies,
        Optional<CallOffer> callOffer) {

    private static final int TICKS_PER_SECOND = 10;

    public HudSnapshot {
        nextWaveEnemies = List.copyOf(nextWaveEnemies);
    }

    /** A snapshot with no call offer, for the moments a wave cannot be called. */
    public HudSnapshot(
            int bits,
            int nodeIntegrity,
            int waveNumber,
            int totalWaves,
            int buildTicksRemaining,
            List<EnemyKind> nextWaveEnemies) {
        this(bits, nodeIntegrity, waveNumber, totalWaves, buildTicksRemaining, nextWaveEnemies, Optional.empty());
    }

    /** The wave counter text, such as "Wave 3/8". */
    public String waveLabel() {
        return "Wave " + waveNumber + "/" + totalWaves;
    }

    /** The build time left in whole seconds, rounded up so the last partial second still shows. */
    public int buildSecondsRemaining() {
        return Math.max(0, (buildTicksRemaining + TICKS_PER_SECOND - 1) / TICKS_PER_SECOND);
    }

    /** Whether the player is between waves and may still build. */
    public boolean isBuilding() {
        return buildTicksRemaining > 0;
    }

    /** The preview icon ids for the next wave's enemy types, in order. */
    public List<String> nextWaveIconIds() {
        return nextWaveEnemies.stream().map(IconIds::enemyIcon).toList();
    }
}
