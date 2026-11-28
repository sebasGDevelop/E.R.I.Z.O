package dev.erizo.firewall.client.render;

import com.badlogic.gdx.math.collision.Ray;
import dev.erizo.firewall.defense.MapLayout;
import dev.erizo.firewall.shared.GridPosition;
import java.util.Optional;

/** Finds the map tile under a pick ray cast from the camera through the mouse. */
public final class GroundPicker {

    private static final float PARALLEL_EPSILON = 1e-6f;

    private final MapLayout map;

    public GroundPicker(MapLayout map) {
        this.map = map;
    }

    /** The tile where the ray meets the ground plane, empty when it misses the map. */
    public Optional<GridPosition> tileUnder(Ray ray) {
        if (Math.abs(ray.direction.y) < PARALLEL_EPSILON) {
            return Optional.empty();
        }
        float distance = -ray.origin.y / ray.direction.y;
        if (distance < 0f) {
            return Optional.empty();
        }
        GridPosition tile = new GridPosition(
                Math.round(ray.origin.x + ray.direction.x * distance),
                Math.round(ray.origin.z + ray.direction.z * distance));
        return map.contains(tile) ? Optional.of(tile) : Optional.empty();
    }
}
