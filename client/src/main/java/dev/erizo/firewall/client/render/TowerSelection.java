package dev.erizo.firewall.client.render;

import dev.erizo.firewall.defense.Tower;
import dev.erizo.firewall.defense.TowerKind;
import dev.erizo.firewall.shared.GridPosition;

/** What the selection panel shows for a placed tower: its kind, range, upgrades and sell value. */
public record TowerSelection(
        TowerKind kind,
        GridPosition position,
        double rangeTiles,
        int upgradeCount,
        int upgradesRemaining,
        int sellRefund) {

    /** The selection summary for a placed tower. */
    public static TowerSelection of(Tower tower) {
        return new TowerSelection(
                tower.kind(),
                tower.position(),
                tower.rangeTiles(),
                tower.upgradeCount(),
                Tower.MAX_UPGRADES - tower.upgradeCount(),
                tower.sellRefund());
    }
}
