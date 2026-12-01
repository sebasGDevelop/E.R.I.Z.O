package dev.erizo.firewall.client.defense;

import dev.erizo.firewall.defense.DefenseMatch;
import dev.erizo.firewall.defense.MapLayout;
import dev.erizo.firewall.defense.TileType;
import dev.erizo.firewall.defense.TowerKind;
import dev.erizo.firewall.shared.GridPosition;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/** What the menu on a free build spot offers: every tower, with its cost and whether it is affordable. */
public record SpotMenuModel(GridPosition spot, List<SpotOption> towerOptions) {

    public SpotMenuModel {
        towerOptions = List.copyOf(towerOptions);
    }

    /** The menu for the clicked tile, empty unless the tile is a build spot with no tower on it. */
    public static Optional<SpotMenuModel> forTile(MapLayout map, DefenseMatch match, GridPosition tile) {
        if (!isFreeBuildSpot(map, match, tile)) {
            return Optional.empty();
        }
        List<SpotOption> options = Arrays.stream(TowerKind.values())
                .map(kind -> new SpotOption(kind, kind.cost(), match.bits().canAfford(kind.cost())))
                .toList();
        return Optional.of(new SpotMenuModel(tile, options));
    }

    private static boolean isFreeBuildSpot(MapLayout map, DefenseMatch match, GridPosition tile) {
        return map.contains(tile) && map.tileAt(tile) == TileType.BUILD && match.towerAt(tile).isEmpty();
    }
}
