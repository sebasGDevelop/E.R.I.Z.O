package dev.erizo.firewall.client.hud;

import dev.erizo.firewall.defense.EnemyKind;
import java.util.List;

/** What the HUD shows at one moment: bits, node integrity, wave progress and the next wave's enemies. */
public record HudSnapshot(
        int bits,
        int nodeIntegrity,
        int waveNumber,
        int totalWaves,
        int buildTicksRemaining,
        List<EnemyKind> nextWaveEnemies) {

    private static final int TICKS_PER_SECOND = 10;

    public HudSnapshot {
        nextWaveEnemies = List.copyOf(nextWaveEnemies);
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
