package dev.erizo.firewall.defense;

import dev.erizo.firewall.content.WaveDefinition;
import java.util.List;

/** Sequences the match's waves: build time before each, spawning, and per-wave clearing with overlap. */
final class WaveSchedule {

    private static final int NOT_STARTED = Integer.MIN_VALUE;
    private static final int COMBAT_CALL_BONUS = 60;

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

    /** Whether a wave can be called now: a wave is waiting and the one before it has fully spawned. */
    boolean canCallNext(int tick) {
        int pending = pendingIndex();
        if (pending >= waves.size()) {
            return false;
        }
        return pending == 0 || predecessorFullySpawned(pending, tick);
    }

    /** The number of the wave a call would start now, or zero when no wave can be called. */
    int nextCallableWaveNumber(int tick) {
        return canCallNext(tick) ? waves.get(pendingIndex()).number() : 0;
    }

    /** The bonus bits a call would pay now: none for wave one, build time saved otherwise, or a flat 60 while enemies linger. */
    int callBonus(int tick) {
        int pending = pendingIndex();
        if (pending == 0) {
            return 0;
        }
        if (spawnIndex == pending) {
            return Math.floorDiv(Math.max(0, currentStartTick - tick), 10) * 2;
        }
        return COMBAT_CALL_BONUS;
    }

    /** Starts the waiting wave on the next tick, rejecting a call the rules do not allow. */
    int callNext(int tick) {
        if (!canCallNext(tick)) {
            throw new WaveCallNotAllowedException("No wave can be called at tick " + tick);
        }
        int pending = pendingIndex();
        int bonus = callBonus(tick);
        spawnIndex = pending;
        currentStartTick = tick + 1;
        return bonus;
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

    private int pendingIndex() {
        for (int index = 0; index < waves.size(); index++) {
            if (!hasStarted(index)) {
                return index;
            }
        }
        return waves.size();
    }

    private boolean predecessorFullySpawned(int pending, int tick) {
        int before = pending - 1;
        return hasStarted(before) && waves.get(before).fullySpawned(tick - startTick[before]);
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
