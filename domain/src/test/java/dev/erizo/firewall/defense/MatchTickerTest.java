package dev.erizo.firewall.defense;

import static org.assertj.core.api.Assertions.assertThat;

import dev.erizo.firewall.content.WaveDefinition;
import dev.erizo.firewall.shared.GridPosition;
import dev.erizo.firewall.shared.Seed;
import java.util.List;
import org.junit.jupiter.api.Test;

class MatchTickerTest {

    private static final int TICK_LIMIT = 20_000;

    private static MatchTicker ticker(List<WaveDefinition> waves, CommandLog log) {
        return new MatchTicker(
                MatchReplayGoldenTest.map(), MatchReplayGoldenTest.path(), waves, log, new DomainEventPublisher());
    }

    private static MatchResult playToTheEnd(MatchTicker ticker) {
        while (!ticker.isOver() && ticker.tick() < TICK_LIMIT) {
            ticker.advance();
        }
        return ticker.result();
    }

    private static MatchResult playLive(List<WaveDefinition> waves, CommandLog recorded) {
        CommandLog live = new CommandLog();
        MatchTicker ticker = ticker(waves, live);
        while (!ticker.isOver() && ticker.tick() < TICK_LIMIT) {
            recorded.commandsAt(ticker.tick()).forEach(live::record);
            ticker.advance();
        }
        return ticker.result();
    }

    @Test
    void advance_runsOneTick() {
        MatchTicker ticker = ticker(MatchReplayGoldenTest.twoMixedWaves(), new CommandLog());

        ticker.advance();

        assertThat(ticker.tick()).isEqualTo(1);
    }

    @Test
    void advance_appliesCommandRecordedForTheCurrentTick() {
        CommandLog log = new CommandLog();
        MatchTicker ticker = ticker(MatchReplayGoldenTest.twoMixedWaves(), log);
        log.record(new PlaceTowerCommand(ticker.tick(), TowerKind.SPIKE_WALL, new GridPosition(2, 1)));

        ticker.advance();

        assertThat(ticker.match().bits().amount()).isEqualTo(60);
    }

    @Test
    void advance_commandForALaterTick_waitsForThatTick() {
        CommandLog log = new CommandLog();
        log.record(new PlaceTowerCommand(5, TowerKind.SPIKE_WALL, new GridPosition(2, 1)));
        MatchTicker ticker = ticker(MatchReplayGoldenTest.twoMixedWaves(), log);

        ticker.advance();

        assertThat(ticker.match().towers()).isEmpty();
    }

    @Test
    void isOver_atStart_isFalse() {
        assertThat(ticker(MatchReplayGoldenTest.twoMixedWaves(), new CommandLog()).isOver()).isFalse();
    }

    @Test
    void playedToTheEnd_reachesTheReplayResult() {
        CommandLog log = MatchReplayGoldenTest.buildUpgradeAndSell();
        MatchResult replayed = new MatchReplay(
                MatchReplayGoldenTest.map(), MatchReplayGoldenTest.path(), MatchReplayGoldenTest.twoMixedWaves())
                .run(new Seed(7), MatchReplayGoldenTest.buildUpgradeAndSell());

        MatchResult played = playToTheEnd(ticker(MatchReplayGoldenTest.twoMixedWaves(), log));

        assertThat(played).isEqualTo(replayed);
    }

    @Test
    void commandsIssuedLiveTickByTick_reachTheSameResultAsTheirReplay() {
        MatchResult live = playLive(MatchReplayGoldenTest.twoMixedWaves(), MatchReplayGoldenTest.buildUpgradeAndSell());

        assertThat(live).isEqualTo(new MatchResult(2, 18, 47, 2837));
    }

    @Test
    void swarmIssuedLive_reachesTheSameResultAsItsReplay() {
        MatchResult live = playLive(MatchReplayGoldenTest.swarmWave(), MatchReplayGoldenTest.valveOnly());

        assertThat(live).isEqualTo(new MatchResult(1, 16, 42, 2142));
    }

    @Test
    void waveNumber_atStart_isTheFirstWave() {
        assertThat(ticker(MatchReplayGoldenTest.twoMixedWaves(), new CommandLog()).waveNumber()).isEqualTo(1);
    }

    @Test
    void buildTicksRemaining_rightAfterAWaveIsCleared_countsDownTheBuildTime() {
        MatchTicker ticker = ticker(MatchReplayGoldenTest.twoMixedWaves(), MatchReplayGoldenTest.buildUpgradeAndSell());
        while (ticker.waveNumber() == 1 && ticker.tick() < TICK_LIMIT) {
            ticker.advance();
        }

        assertThat(ticker.buildTicksRemaining()).isEqualTo(Wave.BUILD_TIME_TICKS - 1);
    }

    @Test
    void waveNumber_afterEveryWaveIsCleared_staysOnTheLastWave() {
        MatchTicker ticker = ticker(MatchReplayGoldenTest.twoMixedWaves(), MatchReplayGoldenTest.buildUpgradeAndSell());

        playToTheEnd(ticker);

        assertThat(ticker.waveNumber()).isEqualTo(2);
    }

    @Test
    void buildTicksRemaining_afterEveryWaveIsCleared_isZero() {
        MatchTicker ticker = ticker(MatchReplayGoldenTest.twoMixedWaves(), MatchReplayGoldenTest.buildUpgradeAndSell());

        playToTheEnd(ticker);

        assertThat(ticker.buildTicksRemaining()).isZero();
    }

    @Test
    void buildTicksRemaining_atTheStart_isTheBuildTimeBeforeWaveOne() {
        MatchTicker ticker = ticker(MatchReplayGoldenTest.twoMixedWaves(), new CommandLog());

        assertThat(ticker.buildTicksRemaining()).isEqualTo(Wave.BUILD_TIME_TICKS);
    }

    @Test
    void buildTicksRemaining_afterOneTick_countsDownFromTheBuildTime() {
        MatchTicker ticker = ticker(MatchReplayGoldenTest.twoMixedWaves(), new CommandLog());

        ticker.advance();

        assertThat(ticker.buildTicksRemaining()).isEqualTo(Wave.BUILD_TIME_TICKS - 1);
    }

    @Test
    void buildTicksRemaining_onceTheFirstWaveHasSpawned_isZero() {
        MatchTicker ticker = ticker(MatchReplayGoldenTest.twoMixedWaves(), new CommandLog());

        while (ticker.buildTicksRemaining() > 0 && ticker.tick() < TICK_LIMIT) {
            ticker.advance();
        }

        assertThat(ticker.buildTicksRemaining()).isZero();
    }

    @Test
    void callWaveAtTheStart_bringsTheFirstWaveForwardWithNoBonus() {
        CommandLog log = new CommandLog();
        log.record(new CallWaveCommand(0));
        MatchTicker ticker = ticker(MatchReplayGoldenTest.twoMixedWaves(), log);

        ticker.advance();
        ticker.advance();

        assertThat(ticker.match().enemies()).isNotEmpty();
    }

    @Test
    void callWaveAtTheStart_keepsTheStartingBits() {
        CommandLog log = new CommandLog();
        log.record(new CallWaveCommand(0));
        MatchTicker ticker = ticker(MatchReplayGoldenTest.twoMixedWaves(), log);

        ticker.advance();

        assertThat(ticker.match().bits().amount()).isEqualTo(Bits.STARTING_AMOUNT);
    }

    @Test
    void callWaveIssuedLiveTickByTick_reachesTheSameResultAsItsReplay() {
        CommandLog recorded = new CommandLog();
        recorded.record(new CallWaveCommand(0));
        recorded.record(new PlaceTowerCommand(0, TowerKind.SPIKE_WALL, new GridPosition(2, 1)));

        MatchResult live = playLive(MatchReplayGoldenTest.twoMixedWaves(), recorded);
        MatchResult replayed = new MatchReplay(
                MatchReplayGoldenTest.map(), MatchReplayGoldenTest.path(), MatchReplayGoldenTest.twoMixedWaves())
                .run(new Seed(7), recorded);

        assertThat(live).isEqualTo(replayed);
    }
}
