package dev.erizo.firewall.client.render;

import dev.erizo.firewall.defense.EnemyKind;
import dev.erizo.firewall.defense.TowerKind;
import java.util.Map;

/** The model ids used to render each tower and enemy kind. */
public final class UnitModelIds {

    private static final Map<TowerKind, String> TOWER_MODELS = Map.of(
            TowerKind.SPIKE_WALL, "tower.spike-wall",
            TowerKind.SCANNER_LENS, "tower.scanner-lens",
            TowerKind.HONEYPOT, "tower.honeypot",
            TowerKind.TRAFFIC_VALVE, "tower.traffic-valve");

    private static final Map<EnemyKind, String> ENEMY_MODELS = Map.of(
            EnemyKind.WORMY, "enemy.wormy",
            EnemyKind.TROJY, "enemy.trojy",
            EnemyKind.PHISHER, "enemy.phisher",
            EnemyKind.BUZZ_CLOUD_MEMBER, "enemy.buzz-cloud-member");

    private UnitModelIds() {
    }

    /** The model id for a tower kind. */
    public static String towerModel(TowerKind kind) {
        return TOWER_MODELS.get(kind);
    }

    /** The model id for an enemy kind. */
    public static String enemyModel(EnemyKind kind) {
        return ENEMY_MODELS.get(kind);
    }
}
