package dev.erizo.firewall.client.defense;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.offset;

import dev.erizo.firewall.client.render.WorldPoint;
import dev.erizo.firewall.defense.Enemy;
import dev.erizo.firewall.defense.EnemyKind;
import dev.erizo.firewall.defense.MapTrace;
import dev.erizo.firewall.infrastructure.content.JsonContentSource;
import dev.erizo.firewall.shared.EnemyId;
import java.util.List;
import org.junit.jupiter.api.Test;

class EnemyTracksTest {

    private final EnemyTracks tracks = new EnemyTracks(MapTrace.of(new JsonContentSource().map("treehouse-grove")).path());
    private final Enemy wormy = Enemy.spawn(new EnemyId(1), EnemyKind.WORMY);

    private void advance(Enemy enemy, int ticks) {
        for (int tick = 0; tick < ticks; tick++) {
            enemy.advance();
        }
    }

    @Test
    void pointAt_newEnemy_standsAtItsCurrentPosition() {
        tracks.capture(List.of(wormy));

        assertThat(tracks.pointAt(wormy.id(), 0.5)).isEqualTo(new WorldPoint(0f, 0f, 1f));
    }

    @Test
    void pointAt_halfwayBetweenTicks_isBetweenTheTwoPositions() {
        tracks.capture(List.of(wormy));
        advance(wormy, 5);
        tracks.capture(List.of(wormy));

        assertThat(tracks.pointAt(wormy.id(), 0.5).x()).isCloseTo(0.25f, offset(1e-4f));
    }

    @Test
    void yawDegrees_movingAlongTheFirstStretch_facesPositiveX() {
        tracks.capture(List.of(wormy));
        advance(wormy, 2);
        tracks.capture(List.of(wormy));

        assertThat(tracks.yawDegrees(wormy.id())).isCloseTo(90f, offset(1e-3f));
    }

    @Test
    void lastKnown_enemyThatLeftPlay_isEmpty() {
        tracks.capture(List.of(wormy));

        tracks.capture(List.of());

        assertThat(tracks.lastKnown(wormy.id())).isEmpty();
    }

    @Test
    void active_listsTheEnemiesFromTheLatestTick() {
        tracks.capture(List.of(wormy));

        assertThat(tracks.active()).containsExactly(wormy);
    }
}
