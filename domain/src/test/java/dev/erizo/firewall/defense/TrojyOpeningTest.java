package dev.erizo.firewall.defense;

import static org.assertj.core.api.Assertions.assertThat;

import static dev.erizo.firewall.defense.MatchFixture.advanceEnemies;

import dev.erizo.firewall.shared.EnemyId;
import java.util.List;
import org.junit.jupiter.api.Test;

class TrojyOpeningTest {

    private static final int TICKS_TO_PASS_HALF_THE_PATH = 138;

    private final DefenseMatch match = MatchFixture.longCable().match();

    private Enemy trojyOfWave(int waveNumber) {
        Enemy trojy = Enemy.spawn(new EnemyId(100), EnemyKind.TROJY, waveNumber);
        match.addEnemy(trojy);
        return trojy;
    }

    private List<Enemy> releasedWormy() {
        return match.enemies().stream().filter(enemy -> enemy.kind() == EnemyKind.WORMY).toList();
    }

    @Test
    void advanceEnemies_whenTrojyPassesHalfThePath_removesIt() {
        Enemy trojy = trojyOfWave(1);

        advanceEnemies(match, TICKS_TO_PASS_HALF_THE_PATH);

        assertThat(trojy.isResolved()).isTrue();
    }

    @Test
    void advanceEnemies_whenTrojyPassesHalfThePath_releasesTwoWormy() {
        trojyOfWave(1);

        advanceEnemies(match, TICKS_TO_PASS_HALF_THE_PATH);

        assertThat(match.activeEnemies()).extracting(Enemy::kind).containsExactly(EnemyKind.WORMY, EnemyKind.WORMY);
    }

    @Test
    void advanceEnemies_whenTrojyOpens_placesTheWormyAtItsPosition() {
        Enemy trojy = trojyOfWave(1);

        advanceEnemies(match, TICKS_TO_PASS_HALF_THE_PATH);

        assertThat(releasedWormy()).extracting(Enemy::progress).containsExactly(trojy.progress(), trojy.progress());
    }

    @Test
    void advanceEnemies_whenTrojyOpens_keepsTheWormyInItsWave() {
        trojyOfWave(4);

        advanceEnemies(match, TICKS_TO_PASS_HALF_THE_PATH);

        assertThat(releasedWormy()).extracting(Enemy::waveNumber).containsExactly(4, 4);
    }

    @Test
    void advanceEnemies_whenTrojyOpens_paysNoBounty() {
        trojyOfWave(1);
        int bitsBefore = match.bits().amount();

        advanceEnemies(match, TICKS_TO_PASS_HALF_THE_PATH);

        assertThat(match.bits().amount()).isEqualTo(bitsBefore);
    }

    @Test
    void advanceEnemies_beforeTrojyPassesHalfThePath_keepsItClosed() {
        trojyOfWave(1);

        advanceEnemies(match, TICKS_TO_PASS_HALF_THE_PATH - 1);

        assertThat(match.activeEnemies()).extracting(Enemy::kind).containsExactly(EnemyKind.TROJY);
    }

    @Test
    void advanceEnemies_60TicksAfterTrojyOpens_doesNotDuplicateItsWormy() {
        trojyOfWave(1);

        advanceEnemies(match, TICKS_TO_PASS_HALF_THE_PATH + 60);

        assertThat(match.activeEnemies()).hasSize(2);
    }

    @Test
    void advanceEnemies_whenTrojyDisinfectedBeforeHalfThePath_releasesNothing() {
        Enemy trojy = trojyOfWave(1);
        advanceEnemies(match, TICKS_TO_PASS_HALF_THE_PATH - 10);
        trojy.takeDamage(trojy.health());

        advanceEnemies(match, 20);

        assertThat(match.enemies()).hasSize(1);
    }
}
