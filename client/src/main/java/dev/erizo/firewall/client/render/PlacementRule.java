package dev.erizo.firewall.client.render;

import dev.erizo.firewall.defense.MapLayout;
import dev.erizo.firewall.defense.TileType;
import dev.erizo.firewall.shared.GridPosition;
import java.util.Set;

/** Decides whether a tower may be placed on a hovered tile, so the ghost can show green or red. */
public final class PlacementRule {

    private final MapLayout map;

    public PlacementRule(MapLayout map) {
        this.map = map;
    }

    /** Whether a tower may be placed on the tile: inside the map, a free BUILD tile. */
    public boolean canPlaceAt(GridPosition position, Set<GridPosition> occupied) {
        return map.contains(position)
                && map.tileAt(position) == TileType.BUILD
                && !occupied.contains(position);
    }
}
