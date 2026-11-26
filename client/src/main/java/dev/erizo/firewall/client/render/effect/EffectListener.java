package dev.erizo.firewall.client.render.effect;

import dev.erizo.firewall.client.render.WorldPoint;
import dev.erizo.firewall.defense.DomainEventListener;
import dev.erizo.firewall.defense.EnemyDisinfected;
import dev.erizo.firewall.defense.TowerPlaced;
import dev.erizo.firewall.shared.EnemyId;
import java.util.Optional;
import java.util.function.Function;

/** Turns the match's domain events into queued visual effects, without touching domain state. */
public final class EffectListener implements DomainEventListener {

    private final EffectQueue queue;
    private final Function<EnemyId, Optional<WorldPoint>> enemyPositions;

    public EffectListener(EffectQueue queue, Function<EnemyId, Optional<WorldPoint>> enemyPositions) {
        this.queue = queue;
        this.enemyPositions = enemyPositions;
    }

    @Override
    public void onTowerPlaced(TowerPlaced event) {
        queue.enqueue(new VisualEffect(
                VisualEffectKind.PLACE, WorldPoint.ofGrid(event.position()), "sfx.tower.place"));
    }

    @Override
    public void onEnemyDisinfected(EnemyDisinfected event) {
        enemyPositions.apply(event.enemyId()).ifPresent(at -> queue.enqueue(
                new VisualEffect(VisualEffectKind.DISINFECT, at, "sfx.enemy.disinfected")));
    }
}
