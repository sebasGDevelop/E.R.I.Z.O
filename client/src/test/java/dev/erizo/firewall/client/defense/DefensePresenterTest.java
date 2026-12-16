package dev.erizo.firewall.client.defense;

import static org.assertj.core.api.Assertions.assertThat;

import dev.erizo.firewall.application.StartMatchUseCase;
import dev.erizo.firewall.community.RecordedCommand;
import dev.erizo.firewall.content.WaveDefinition;
import dev.erizo.firewall.content.WaveGroupDefinition;
import dev.erizo.firewall.defense.DomainEventPublisher;
import dev.erizo.firewall.defense.EnemyKind;
import dev.erizo.firewall.defense.TargetStrategyKind;
import dev.erizo.firewall.defense.TowerKind;
import dev.erizo.firewall.defense.UpgradeKind;
import dev.erizo.firewall.infrastructure.content.JsonContentSource;
import dev.erizo.firewall.shared.GridPosition;
import java.util.List;
import org.junit.jupiter.api.Test;

class DefensePresenterTest {

    private static final float ONE_TICK = 0.1f;
    private static final GridPosition BUILD_TILE = new GridPosition(3, 2);
    private static final GridPosition PATH_TILE = new GridPosition(2, 1);
    private static final int TICK_LIMIT = 20_000;

    private static List<WaveDefinition> waves() {
        return List.of(
                new WaveDefinition(1, List.of(new WaveGroupDefinition("wormy", 1, 0, 0))),
                new WaveDefinition(2, List.of(new WaveGroupDefinition("wormy", 1, 0, 0))),
                new WaveDefinition(3, List.of(new WaveGroupDefinition("trojy", 1, 0, 0))));
    }

    private DefensePresenter presenter() {
        StartMatchUseCase startMatch = new StartMatchUseCase(new JsonContentSource().map("treehouse-grove"), waves());
        return new DefensePresenter(
                startMatch,
                startMatch.path(),
                waves(),
                new DomainEventPublisher());
    }

    private static void runUntilOver(DefensePresenter presenter) {
        while (!presenter.isOver() && presenter.tick() < TICK_LIMIT) {
            presenter.update(ONE_TICK);
        }
    }

    private static DefensePresenter withSpikeWall(DefensePresenter presenter) {
        presenter.placeTower(TowerKind.SPIKE_WALL, BUILD_TILE);
        presenter.update(ONE_TICK);
        return presenter;
    }

    @Test
    void update_oneTickOfTime_advancesOneTick() {
        DefensePresenter presenter = presenter();

        presenter.update(ONE_TICK);

        assertThat(presenter.tick()).isEqualTo(1);
    }

    @Test
    void tutorial_waitsForInputAndRecordsEachCommandOnItsOwnTick() {
        DefensePresenter presenter = presenter();
        presenter.applyPendingCommand();
        assertThat(presenter.tick()).isZero();
        assertThat(presenter.placeTower(TowerKind.SPIKE_WALL, BUILD_TILE)).isTrue();
        presenter.applyPendingCommand();
        presenter.applyPendingCommand();
        assertThat(presenter.tick()).isEqualTo(1);
        assertThat(presenter.upgrade(BUILD_TILE, UpgradeKind.EXTENDED_RANGE)).isTrue();
        presenter.applyPendingCommand();
        assertThat(presenter.tick()).isEqualTo(2);
        assertThat(presenter.callWave()).isTrue();
        presenter.update(ONE_TICK);
        assertThat(presenter.buildTicksRemaining()).isZero();
        assertThat(presenter.recordedCommands()).containsExactly(
                RecordedCommand.placeTower(0, TowerKind.SPIKE_WALL, BUILD_TILE),
                RecordedCommand.upgradeTower(1, BUILD_TILE, UpgradeKind.EXTENDED_RANGE),
                RecordedCommand.callWave(2));
    }

    @Test
    void placeTower_onAFreeBuildTile_placesItOnTheNextTick() {
        DefensePresenter presenter = presenter();
        presenter.placeTower(TowerKind.SPIKE_WALL, BUILD_TILE);

        presenter.update(ONE_TICK);

        assertThat(presenter.match().towerAt(BUILD_TILE)).isPresent();
    }

    @Test
    void recordedCommands_holdEveryAcceptedCommandForSubmission() {
        DefensePresenter presenter = withSpikeWall(presenter());
        presenter.cycleStrategy(BUILD_TILE);
        presenter.update(ONE_TICK);
        presenter.sell(BUILD_TILE);

        assertThat(presenter.recordedCommands()).containsExactly(
                RecordedCommand.placeTower(0, TowerKind.SPIKE_WALL, BUILD_TILE),
                RecordedCommand.changeTarget(1, BUILD_TILE, TargetStrategyKind.STRONGEST),
                RecordedCommand.sellTower(2, BUILD_TILE));
    }

    @Test
    void recordedCommands_leaveOutRefusedCommands() {
        DefensePresenter presenter = presenter();
        presenter.placeTower(TowerKind.SPIKE_WALL, PATH_TILE);

        assertThat(presenter.recordedCommands()).isEmpty();
    }
    @Test
    void placeTower_onAPathTile_isRefused() {
        assertThat(presenter().placeTower(TowerKind.SPIKE_WALL, PATH_TILE)).isFalse();
    }

    @Test
    void placeTower_secondCommandInTheSameTick_isRefused() {
        DefensePresenter presenter = presenter();
        presenter.placeTower(TowerKind.TRAFFIC_VALVE, BUILD_TILE);

        assertThat(presenter.placeTower(TowerKind.SPIKE_WALL, new GridPosition(3, 4))).isFalse();
    }

    @Test
    void upgrade_affordable_raisesTheTowerRange() {
        DefensePresenter presenter = withSpikeWall(presenter());
        presenter.upgrade(BUILD_TILE, UpgradeKind.EXTENDED_RANGE);

        presenter.update(ONE_TICK);

        assertThat(presenter.menuAt(BUILD_TILE).orElseThrow().builtTower().orElseThrow().rangeTiles()).isEqualTo(3.0);
    }

    @Test
    void upgrade_emptyTile_isRefused() {
        assertThat(presenter().upgrade(BUILD_TILE, UpgradeKind.EXTENDED_RANGE)).isFalse();
    }

    @Test
    void sell_placedTower_removesItOnTheNextTick() {
        DefensePresenter presenter = withSpikeWall(presenter());
        presenter.sell(BUILD_TILE);

        presenter.update(ONE_TICK);

        assertThat(presenter.match().towerAt(BUILD_TILE)).isEmpty();
    }

    @Test
    void sell_emptyTile_isRefused() {
        assertThat(presenter().sell(BUILD_TILE)).isFalse();
    }

    @Test
    void strategyAt_newTower_isFirst() {
        assertThat(withSpikeWall(presenter()).strategyAt(BUILD_TILE)).isEqualTo(TargetStrategyKind.FIRST);
    }

    @Test
    void cycleStrategy_fromFirst_movesToStrongest() {
        DefensePresenter presenter = withSpikeWall(presenter());

        presenter.cycleStrategy(BUILD_TILE);

        assertThat(presenter.strategyAt(BUILD_TILE)).isEqualTo(TargetStrategyKind.STRONGEST);
    }

    @Test
    void cycleStrategy_emptyTile_keepsTheDefault() {
        DefensePresenter presenter = presenter();

        presenter.cycleStrategy(BUILD_TILE);

        assertThat(presenter.strategyAt(BUILD_TILE)).isEqualTo(TargetStrategyKind.FIRST);
    }

    @Test
    void update_acrossEveryWave_playsTheMatchToTheEndWithoutStopping() {
        DefensePresenter presenter = withSpikeWall(presenter());

        runUntilOver(presenter);

        assertThat(presenter.isOver()).isTrue();
    }

    @Test
    void nextWaveEnemies_duringTheFirstWave_previewsTheSecondWave() {
        assertThat(presenter().nextWaveEnemies()).containsExactly(EnemyKind.WORMY);
    }

    @Test
    void callOffer_duringBuildTimeBeforeWaveOne_offersTheFirstWave() {
        assertThat(presenter().callOffer().orElseThrow().waveNumber()).isEqualTo(1);
    }

    @Test
    void callWave_duringBuildTimeBeforeWaveOne_isRecorded() {
        assertThat(presenter().callWave()).isTrue();
    }

    @Test
    void callWave_broughtForward_spawnsTheFirstWaveSoon() {
        DefensePresenter presenter = presenter();
        presenter.callWave();

        for (int i = 0; i < 5; i++) {
            presenter.update(ONE_TICK);
        }

        assertThat(presenter.match().activeEnemies()).isNotEmpty();
    }

    @Test
    void tracks_onceTheFirstWaveHasSpawned_knowWhereTheEnemyStands() {
        DefensePresenter presenter = presenter();

        while (presenter.tracks().active().isEmpty() && presenter.tick() < TICK_LIMIT) {
            presenter.update(ONE_TICK);
        }

        assertThat(presenter.tracks().active()).hasSize(1);
    }
}
