package dev.erizo.firewall.client.render;

import dev.erizo.firewall.defense.Enemy;

/** A small bar above an enemy showing how much integrity it has left. */
public record HealthBar(WorldPoint at, int health, int maxHealth) {

    /** The health bar for an enemy drawn at the given world point. */
    public static HealthBar of(Enemy enemy, WorldPoint at) {
        return new HealthBar(at, enemy.health(), enemy.kind().stats().health());
    }

    /** Whether the bar is shown: only for damaged enemies still in play. */
    public boolean isVisible() {
        return health > 0 && health < maxHealth;
    }

    /** The filled share of the bar, from 0 to 1. */
    public float fill() {
        if (maxHealth <= 0) {
            return 0f;
        }
        return Math.max(0f, Math.min(1f, (float) health / maxHealth));
    }
}
