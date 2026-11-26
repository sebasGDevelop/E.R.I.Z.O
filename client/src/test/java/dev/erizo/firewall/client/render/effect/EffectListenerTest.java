package dev.erizo.firewall.client.render.effect;

import static org.assertj.core.api.Assertions.assertThat;

import dev.erizo.firewall.client.render.WorldPoint;
import dev.erizo.firewall.defense.EnemyDisinfected;
import dev.erizo.firewall.defense.TowerKind;
import dev.erizo.firewall.defense.TowerPlaced;
import dev.erizo.firewall.shared.EnemyId;
import dev.erizo.firewall.shared.GridPosition;
import dev.erizo.firewall.shared.TowerId;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class EffectListenerTest {

    private final EffectQueue queue = new EffectQueue();

    @Test
    void onTowerPlaced_queuesPlaceEffectAtTheTile() {
        EffectListener listener = new EffectListener(queue, id -> Optional.empty());

        listener.onTowerPlaced(
                new TowerPlaced(new TowerId(1), TowerKind.SPIKE_WALL, new GridPosition(3, 4)));

        assertThat(queue.poll()).contains(
                new VisualEffect(VisualEffectKind.PLACE, new WorldPoint(3f, 0f, 4f), "sfx.tower.place"));
    }

    @Test
    void onEnemyDisinfected_withKnownPosition_queuesDisinfectEffect() {
        WorldPoint where = new WorldPoint(5f, 0f, 2f);
        EffectListener listener = new EffectListener(queue, id -> Optional.of(where));

        listener.onEnemyDisinfected(new EnemyDisinfected(new EnemyId(7), 5));

        assertThat(queue.poll()).map(VisualEffect::kind).contains(VisualEffectKind.DISINFECT);
    }

    @Test
    void onEnemyDisinfected_withUnknownPosition_queuesNothing() {
        EffectListener listener = new EffectListener(queue, id -> Optional.empty());

        listener.onEnemyDisinfected(new EnemyDisinfected(new EnemyId(7), 5));

        assertThat(queue.isEmpty()).isTrue();
    }
}
