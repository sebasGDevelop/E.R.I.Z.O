package dev.erizo.firewall.client.defense;

import dev.erizo.firewall.client.render.WorldPoint;
import dev.erizo.firewall.defense.EnemyPath;

/** Where an enemy is drawn along the path, between tile centers rather than snapped to a tile. */
public final class PathPoint {

    private PathPoint() {
    }

    /** The world point at the given distance along the path, clamped to its ends. */
    public static WorldPoint at(EnemyPath path, double progress) {
        double clamped = Math.max(0.0, Math.min(progress, path.length()));
        int wholeTiles = (int) Math.floor(clamped);
        WorldPoint from = WorldPoint.ofGrid(path.positionAt(wholeTiles));
        WorldPoint to = WorldPoint.ofGrid(path.positionAt(wholeTiles + 1));
        return from.interpolateTo(to, clamped - wholeTiles);
    }
}
