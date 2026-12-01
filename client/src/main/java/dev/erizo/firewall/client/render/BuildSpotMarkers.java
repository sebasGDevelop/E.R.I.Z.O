package dev.erizo.firewall.client.render;

import dev.erizo.firewall.defense.DefenseMatch;
import dev.erizo.firewall.defense.MapLayout;
import dev.erizo.firewall.defense.TileType;
import dev.erizo.firewall.shared.GridPosition;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Decides which build spots get a marker ring: every free one, with the hovered one highlighted. */
public final class BuildSpotMarkers {

    private final List<GridPosition> spots;

    public BuildSpotMarkers(MapLayout map) {
        this.spots = buildSpotsOf(map);
    }

    /** One marker per build spot with no tower on it, in row order. */
    public List<SpotMarker> markers(DefenseMatch match, Optional<GridPosition> hovered) {
        return spots.stream()
                .filter(spot -> match.towerAt(spot).isEmpty())
                .map(spot -> new SpotMarker(spot, hovered.filter(spot::equals).isPresent()))
                .toList();
    }

    private static List<GridPosition> buildSpotsOf(MapLayout map) {
        List<GridPosition> found = new ArrayList<>();
        for (int y = 0; y < map.height(); y++) {
            for (int x = 0; x < map.width(); x++) {
                GridPosition position = new GridPosition(x, y);
                if (map.tileAt(position) == TileType.BUILD) {
                    found.add(position);
                }
            }
        }
        return List.copyOf(found);
    }
}
