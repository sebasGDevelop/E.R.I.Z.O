package dev.erizo.firewall.defense;

import java.util.List;
import java.util.Optional;

/** Spots disguised enemies in range every tick and deals its damage to a visible target each cooldown. */
final class ScannerLensBehavior extends CooldownBehavior {

    @Override
    protected void observe(List<Enemy> enemiesInRange) {
        enemiesInRange.forEach(Enemy::spot);
    }

    @Override
    protected boolean fire(Tower tower, List<Enemy> enemiesInRange, EnemyPath path) {
        List<Enemy> targetable = enemiesInRange.stream().filter(Enemy::canBeTargeted).toList();
        Optional<Enemy> target = tower.targetStrategy().choose(targetable, tower.position(), path);
        target.ifPresent(enemy -> enemy.takeDamage(tower.damage()));
        return target.isPresent();
    }
}
