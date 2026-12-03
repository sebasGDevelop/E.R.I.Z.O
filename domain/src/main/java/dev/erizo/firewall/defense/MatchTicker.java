package dev.erizo.firewall.defense;

import dev.erizo.firewall.content.WaveDefinition;
import java.util.List;

/** Advances a match one tick at a time, in the same order for live play and for replays. */
public final class MatchTicker {

    private static final double NORMAL_DAILY_MODIFIER = 1.0;

    private final DefenseMatch match;
    private final CommandLog commandLog;
    private final ScoreCalculator scoreCalculator;
    private int tick;

    public MatchTicker(
            MapLayout map,
            EnemyPath path,
            List<WaveDefinition> waves,
            CommandLog commandLog,
            DomainEventPublisher events) {
        this(map, path, waves, Bits.STARTING_AMOUNT, commandLog, events);
    }

    public MatchTicker(
            MapLayout map,
            EnemyPath path,
            List<WaveDefinition> waves,
            int startingBits,
            CommandLog commandLog,
            DomainEventPublisher events) {
        this.match = DefenseMatch.start(map, path, waves, startingBits, events);
        this.commandLog = commandLog;
        this.scoreCalculator = new ScoreCalculator();
        this.tick = 0;
    }

    /** Runs one tick: the commands due now, then spawns, towers, enemies and wave progress. */
    public void advance() {
        for (MatchCommand command : commandLog.commandsAt(tick)) {
            command.applyTo(match);
        }
        match.spawnDueEnemies(tick);
        match.tickTowers();
        match.advanceEnemies();
        match.advanceWaves(tick);
        tick++;
    }

    /** Whether the match has ended: the node fell, or every wave is cleared and no command is pending. */
    public boolean isOver() {
        return match.isLost()
                || (match.allWavesCleared()
                        && match.activeEnemies().isEmpty()
                        && tick > commandLog.lastCommandTick());
    }

    /** The match's tallies and score as they stand now. */
    public MatchResult result() {
        long score = scoreCalculator.score(
                match.wavesCleared(),
                match.nodeIntegrity().value(),
                match.bits().amount(),
                match.towersSold(),
                NORMAL_DAILY_MODIFIER);
        return new MatchResult(
                match.wavesCleared(),
                match.nodeIntegrity().value(),
                match.bits().amount(),
                score);
    }

    /** The running match, for views that read its state. */
    public DefenseMatch match() {
        return match;
    }

    /** The next tick to run; a command recorded for this tick applies on the next advance. */
    public int tick() {
        return tick;
    }

    public int waveNumber() {
        return match.currentWaveNumber();
    }

    public int buildTicksRemaining() {
        return match.buildTicksRemaining(tick);
    }
}
