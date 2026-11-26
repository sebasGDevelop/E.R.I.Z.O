package dev.erizo.firewall.client.hud;

import dev.erizo.firewall.defense.EnemyKind;
import dev.erizo.firewall.defense.TowerKind;
import java.util.Map;

/** The icon ids the HUD shows for towers, enemies and its own counters. */
public final class IconIds {

    public static final String BITS = "icon.hud.bits";
    public static final String NODE_INTEGRITY = "icon.hud.node-integrity";
    public static final String WAVE = "icon.hud.wave";

    private static final Map<TowerKind, String> TOWER_ICONS = Map.of(
            TowerKind.SPIKE_WALL, "icon.tower.spike-wall",
            TowerKind.SCANNER_LENS, "icon.tower.scanner-lens",
            TowerKind.HONEYPOT, "icon.tower.honeypot",
            TowerKind.TRAFFIC_VALVE, "icon.tower.traffic-valve");

    private static final Map<EnemyKind, String> ENEMY_ICONS = Map.of(
            EnemyKind.WORMY, "icon.enemy.wormy",
            EnemyKind.TROJY, "icon.enemy.trojy",
            EnemyKind.PHISHER, "icon.enemy.phisher",
            EnemyKind.BUZZ_CLOUD_MEMBER, "icon.enemy.buzz-cloud");

    private IconIds() {
    }

    /** The shop icon id for a tower kind. */
    public static String towerIcon(TowerKind kind) {
        return TOWER_ICONS.get(kind);
    }

    /** The preview icon id for an enemy kind. */
    public static String enemyIcon(EnemyKind kind) {
        return ENEMY_ICONS.get(kind);
    }
}
