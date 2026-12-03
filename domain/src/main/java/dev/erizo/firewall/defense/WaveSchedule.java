package dev.erizo.firewall.defense;

import dev.erizo.firewall.content.WaveDefinition;
import java.util.List;

/** Sequences the match's waves: build time before each, spawning, and per-wave clearing with overlap. */
final class WaveSchedule {

    private static final int NOT_STARTED = Integer.MIN_VALUE;

    private final List<Wave> waves;
    private final int[] startTick;
    private final boolean[] cleared;
    private int spawnIndex;
    private int currentStartTick;
    private int wavesCleared;

    WaveSchedule(List<WaveDefinition> definitions, WaveBuilder builder) {
        this.waves = definitions.stream().map(builder::build).toList();
        this.startTick = new int[waves.size()];
        this.cleared = new boolean[waves.size()];
        for (int i = 0; i < startTick.length; i++) {
            startTick[i] = NOT_STARTED;
        }
        this.spawnIndex = 0;
        this.currentStartTick = Wave.BUILD_TIME_TICKS;
        this.wavesCleared = 0;
    }

    /** Spawns into the match whatever the wave now spawning releases at this tick. */
    void spawnDue(DefenseMatch match, EnemyFactory factory, int tick) {
        if (!isSpawning() || tick < currentStartTick) {
            return;
        }
        startTick[spawnIndex] = currentStartTick;
        current().spawnAt(tick - currentStartTick, factory).forEach(match::addEnemy);
    }

    /** Moves to the next wave once the current one is fully spawned and the board is clear, then clears finished waves. */
    void advance(DefenseMatch match, int tick) {
        progressSpawning(tick, match);
        clearFinishedWaves(match, tick);
    }

    boolean allWavesCleared() {
        return wavesCleared >= waves.size();
    }

    /** The number of the wave being fought or built for, or the last wave once all are cleared. */
    int currentWaveNumber() {
        if (isSpawning()) {
            return current().number();
        }
        return waves.isEmpty() ? 0 : waves.get(waves.size() - 1).number();
    }

    /** The build ticks left before the wave now spawning starts, zero once it has started. */
    int buildTicksRemaining(int tick) {
        if (!isSpawning()) {
            return 0;
        }
        return Math.max(0, currentStartTick - tick);
    }

    int wavesCleared() {
        return wavesCleared;
    }

    private void progressSpawning(int tick, DefenseMatch match) {
        if (!isSpawning() || tick < currentStartTick) {
            return;
        }
        if (!current().fullySpawned(tick - currentStartTick)) {
            return;
        }
        if (!match.activeEnemies().isEmpty()) {
            return;
        }
        spawnIndex++;
        currentStartTick = tick + Wave.BUILD_TIME_TICKS;
    }

    private void clearFinishedWaves(DefenseMatch match, int tick) {
        for (int index = 0; index < waves.size(); index++) {
            if (cleared[index] || !hasStarted(index)) {
                continue;
            }
            Wave wave = waves.get(index);
            if (!wave.fullySpawned(tick - startTick[index])) {
                continue;
            }
            if (match.hasActiveEnemiesOfWave(wave.number())) {
                continue;
            }
            cleared[index] = true;
            wavesCleared++;
            match.publish(new WaveCleared(wave.number()));
        }
    }

    private boolean isSpawning() {
        return spawnIndex < waves.size();
    }

    private boolean hasStarted(int index) {
        return startTick[index] != NOT_STARTED;
    }

    private Wave current() {
        return waves.get(spawnIndex);
    }
}
