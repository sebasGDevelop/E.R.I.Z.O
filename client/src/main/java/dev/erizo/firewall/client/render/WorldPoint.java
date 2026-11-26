package dev.erizo.firewall.client.render;

import dev.erizo.firewall.shared.GridPosition;

/**
 * A point on the ground plane in world units, where a grid cell (x, y) maps to (x, 0, z=y).
 */
public record WorldPoint(float x, float y, float z) {

    /** The world point at the center of the ground plane for a grid cell. */
    public static WorldPoint ofGrid(GridPosition position) {
        return new WorldPoint(position.x(), 0f, position.y());
    }

    /** The point a fraction alpha of the way from this point toward the target, clamped to the segment. */
    public WorldPoint interpolateTo(WorldPoint target, double alpha) {
        float clamped = (float) Math.max(0.0, Math.min(1.0, alpha));
        return new WorldPoint(
                x + (target.x - x) * clamped,
                y + (target.y - y) * clamped,
                z + (target.z - z) * clamped);
    }
}
