package dev.erizo.firewall.defense;

import static org.assertj.core.api.Assertions.assertThat;

import static dev.erizo.firewall.defense.MatchFixture.advanceEnemies;

import dev.erizo.firewall.shared.EnemyId;
import org.junit.jupiter.api.Test;

class WormyDuplicationTest {

    private static final int DUPLICATION_AGE = 60;

    private final DefenseMatch match = MatchFixture.longCable().match();

    private Enemy wormyOfWave(int waveNumber) {
        Enemy wormy = Enemy.spawn(new EnemyId(100), EnemyKind.WORMY, waveNumber);
        match.addEnemy(wormy);
        return wormy;
    }

    @Test
    void advanceEnemies_whenWormyAged60Ticks_addsOneWormy() {
        wormyOfWave(1);

        advanceEnemies(match, DUPLICATION_AGE);

        assertThat(match.activeEnemies()).extracting(Enemy::kind).containsExactly(EnemyKind.WORMY, EnemyKind.WORMY);
    }

    @Test
    void advanceEnemies_whenWormyAged59Ticks_addsNothing() {
        wormyOfWave(1);

        advanceEnemies(match, DUPLICATION_AGE - 1);

        assertThat(match.activeEnemies()).hasSize(1);
    }

    @Test
    void advanceEnemies_whenWormyDuplicates_placesTheCopyAtItsPosition() {
        Enemy original = wormyOfWave(1);

        advanceEnemies(match, DUPLICATION_AGE);

        assertThat(match.activeEnemies().get(1).progress()).isEqualTo(original.progress());
    }

    @Test
    void advanceEnemies_whenWormyDuplicates_keepsTheCopyInTheSameWave() {
        wormyOfWave(3);

        advanceEnemies(match, DUPLICATION_AGE);

        assertThat(match.activeEnemies().get(1).waveNumber()).isEqualTo(3);
    }

    @Test
    void advanceEnemies_whenWormyDuplicates_givesTheCopyItsOwnId() {
        Enemy original = wormyOfWave(1);

        advanceEnemies(match, DUPLICATION_AGE);

        assertThat(match.activeEnemies().get(1).id()).isNotEqualTo(original.id());
    }

    @Test
    void advanceEnemies_longAfterDuplicating_keepsOneCopyPerOriginalWormy() {
        wormyOfWave(1);

        advanceEnemies(match, DUPLICATION_AGE * 2);

        assertThat(match.activeEnemies()).hasSize(2);
    }

    @Test
    void advanceEnemies_whenWormyDisinfectedBefore60Ticks_addsNothing() {
        Enemy wormy = wormyOfWave(1);
        advanceEnemies(match, DUPLICATION_AGE - 10);
        wormy.takeDamage(wormy.health());

        advanceEnemies(match, 20);

        assertThat(match.enemies()).hasSize(1);
    }
}
