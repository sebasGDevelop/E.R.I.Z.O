package dev.erizo.firewall.client.defense;

import static org.assertj.core.api.Assertions.assertThat;

import dev.erizo.firewall.application.StartMatchUseCase;
import dev.erizo.firewall.client.mission.MissionOffer;
import dev.erizo.firewall.content.WaveDefinition;
import dev.erizo.firewall.content.WaveGroupDefinition;
import dev.erizo.firewall.defense.DomainEventPublisher;
import dev.erizo.firewall.defense.EnemyKind;
import dev.erizo.firewall.defense.ReleaseOneMap;
import dev.erizo.firewall.defense.TargetStrategyKind;
import dev.erizo.firewall.defense.TowerKind;
import dev.erizo.firewall.defense.UpgradeKind;
import dev.erizo.firewall.missions.InterceptMessageMission;
import dev.erizo.firewall.missions.Mission;
import dev.erizo.firewall.missions.MissionSchedule;
import dev.erizo.firewall.shared.GridPosition;
import java.util.List;
import org.junit.jupiter.api.Test;

class DefensePresenterTest {

    private static final float ONE_TICK = 0.1f;
    private static final GridPosition BUILD_TILE = new GridPosition(3, 2);
    private static final GridPosition PATH_TILE = new GridPosition(2, 1);
    private static final int TICK_LIMIT = 20_000;

    private final Mission intercept = new InterceptMessageMission("intercept-the-message");

    private static List<WaveDefinition> waves() {
        return List.of(
                new WaveDefinition(1, List.of(new WaveGroupDefinition("wormy", 1, 0, 0))),
                new WaveDefinition(2, List.of(new WaveGroupDefinition("wormy", 1, 0, 0))),
                new WaveDefinition(3, List.of(new WaveGroupDefinition("trojy", 1, 0, 0))));
    }

    private DefensePresenter presenter() {
        return new DefensePresenter(
                new StartMatchUseCase(ReleaseOneMap.layout(), ReleaseOneMap.path(), waves()),
                ReleaseOneMap.path(),
                waves(),
                new MissionOffer(MissionSchedule.forReleaseOne(intercept, intercept)),
                new DomainEventPublisher());
    }

    private static void runUntilPausedOrOver(DefensePresenter presenter) {
        while (!presenter.isPaused() && !presenter.isOver() && presenter.tick() < TICK_LIMIT) {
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
    void placeTower_onAFreeBuildTile_placesItOnTheNextTick() {
        DefensePresenter presenter = presenter();
        presenter.placeTower(TowerKind.SPIKE_WALL, BUILD_TILE);

        presenter.update(ONE_TICK);

        assertThat(presenter.match().towerAt(BUILD_TILE)).isPresent();
    }

    @Test
    void placeTower_onAPathTile_isRefused() {
        assertThat(presenter().placeTower(TowerKind.SPIKE_WALL, PATH_TILE)).isFalse();
    }

    @Test
    void placeTower_secondCommandInTheSameTick_isRefused() {
        DefensePresenter presenter = presenter();
        presenter.placeTower(TowerKind.TRAFFIC_VALVE, BUILD_TILE);

        assertThat(presenter.placeTower(TowerKind.SPIKE_WALL, new GridPosition(3, 3))).isFalse();
    }

    @Test
    void upgrade_affordable_raisesTheTowerRange() {
        DefensePresenter presenter = withSpikeWall(presenter());
        presenter.upgrade(BUILD_TILE, UpgradeKind.EXTENDED_RANGE);

        presenter.update(ONE_TICK);

        assertThat(presenter.selectionAt(BUILD_TILE).orElseThrow().rangeTiles()).isEqualTo(3.0);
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
    void update_afterWaveTwoIsCleared_pausesForTheMission() {
        DefensePresenter presenter = withSpikeWall(presenter());

        runUntilPausedOrOver(presenter);

        assertThat(presenter.pendingMission()).contains(intercept);
    }

    @Test
    void update_whilePaused_doesNotAdvance() {
        DefensePresenter presenter = withSpikeWall(presenter());
        runUntilPausedOrOver(presenter);
        int pausedAt = presenter.tick();

        presenter.update(1.0f);

        assertThat(presenter.tick()).isEqualTo(pausedAt);
    }

    @Test
    void answerMission_correctAnswer_addsTheBitsAfterResuming() {
        DefensePresenter presenter = withSpikeWall(presenter());
        runUntilPausedOrOver(presenter);
        int bitsBefore = presenter.match().bits().amount();
        presenter.answerMission(0);
        presenter.resume();

        presenter.update(ONE_TICK);

        assertThat(presenter.match().bits().amount()).isEqualTo(bitsBefore + 40);
    }

    @Test
    void answeredMission_countsTowardTheFinalScore() {
        DefensePresenter presenter = withSpikeWall(presenter());
        runUntilPausedOrOver(presenter);
        presenter.answerMission(0);
        presenter.resume();

        runUntilPausedOrOver(presenter);

        assertThat(presenter.match().missionsCompleted()).isEqualTo(1);
    }

    @Test
    void nextWaveEnemies_duringTheFirstWave_previewsTheSecondWave() {
        assertThat(presenter().nextWaveEnemies()).containsExactly(EnemyKind.WORMY);
    }

    @Test
    void tracks_afterATick_knowWhereTheSpawnedEnemyStands() {
        DefensePresenter presenter = presenter();

        presenter.update(ONE_TICK);

        assertThat(presenter.tracks().active()).hasSize(1);
    }
}
