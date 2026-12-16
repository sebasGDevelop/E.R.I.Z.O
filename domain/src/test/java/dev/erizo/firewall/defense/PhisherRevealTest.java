package dev.erizo.firewall.defense;

import static dev.erizo.firewall.defense.MatchFixture.advanceEnemies;
import static dev.erizo.firewall.defense.MatchFixture.walked;
import static org.assertj.core.api.Assertions.assertThat;

import dev.erizo.firewall.shared.EnemyId;
import dev.erizo.firewall.shared.GridPosition;
import org.junit.jupiter.api.Test;

class PhisherRevealTest {

    private static final int TICKS_TO_REACH_LENS_RANGE = 30;
    private static final GridPosition LENS_SPOT = new GridPosition(5, 2);

    private final DefenseMatch match = MatchFixture.straightCable().withStartingBits(200).match();

    private Enemy enemyInLensRange(long id, EnemyKind kind) {
        Enemy enemy = walked(Enemy.spawn(new EnemyId(id), kind), TICKS_TO_REACH_LENS_RANGE);
        match.addEnemy(enemy);
        return enemy;
    }

    private void runTick() {
        match.tickTowers();
        match.advanceEnemies();
    }

    @Test
    void tickTowers_whenPhisherEntersScannerLensRange_keepsItDisguisedThatTick() {
        match.placeTower(TowerKind.SCANNER_LENS, LENS_SPOT);
        Enemy phisher = enemyInLensRange(100, EnemyKind.PHISHER);

        match.tickTowers();

        assertThat(phisher.canBeTargeted()).isFalse();
    }

    @Test
    void runTick_whenPhisherEntersScannerLensRange_revealsItForTheNextTick() {
        match.placeTower(TowerKind.SCANNER_LENS, LENS_SPOT);
        Enemy phisher = enemyInLensRange(100, EnemyKind.PHISHER);

        runTick();

        assertThat(phisher.canBeTargeted()).isTrue();
    }

    @Test
    void runTick_whenPhisherEntersScannerLensRange_dealsNoDamageThatTick() {
        match.placeTower(TowerKind.SCANNER_LENS, LENS_SPOT);
        Enemy phisher = enemyInLensRange(100, EnemyKind.PHISHER);

        runTick();

        assertThat(phisher.health()).isEqualTo(8);
    }

    @Test
    void tickTowers_onTheTickAfterTheReveal_damagesThePhisher() {
        match.placeTower(TowerKind.SCANNER_LENS, LENS_SPOT);
        Enemy phisher = enemyInLensRange(100, EnemyKind.PHISHER);
        runTick();

        match.tickTowers();

        assertThat(phisher.health()).isEqualTo(8 - 1);
    }

    @Test
    void advanceEnemies_afterTheRevealedPhisherLeavesLensRange_keepsItRevealed() {
        match.placeTower(TowerKind.SCANNER_LENS, LENS_SPOT);
        Enemy phisher = enemyInLensRange(100, EnemyKind.PHISHER);
        runTick();

        advanceEnemies(match, 60);

        assertThat(phisher.canBeTargeted()).isTrue();
    }

    @Test
    void runTick_whenPhisherEntersWhileTheLensCoolsDown_stillRevealsIt() {
        match.placeTower(TowerKind.SCANNER_LENS, LENS_SPOT);
        match.addEnemy(walked(Enemy.spawn(new EnemyId(100), EnemyKind.TROJY), 50));
        match.tickTowers();
        Enemy phisher = enemyInLensRange(101, EnemyKind.PHISHER);

        runTick();

        assertThat(phisher.canBeTargeted()).isTrue();
    }

    @Test
    void runTick_withOnlyASpikeWallInRange_keepsThePhisherDisguised() {
        match.placeTower(TowerKind.SPIKE_WALL, new GridPosition(3, 2));
        Enemy phisher = enemyInLensRange(100, EnemyKind.PHISHER);

        runTick();

        assertThat(phisher.canBeTargeted()).isFalse();
    }
}
