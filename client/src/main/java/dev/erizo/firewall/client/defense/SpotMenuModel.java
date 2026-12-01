package dev.erizo.firewall.client.defense;

import dev.erizo.firewall.defense.DefenseMatch;
import dev.erizo.firewall.defense.MapLayout;
import dev.erizo.firewall.defense.TargetStrategyKind;
import dev.erizo.firewall.defense.TileType;
import dev.erizo.firewall.defense.TowerKind;
import dev.erizo.firewall.shared.GridPosition;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/** What the menu on a build spot offers: towers to build on a free spot, or the menu of the tower on it. */
public record SpotMenuModel(GridPosition spot, List<SpotOption> towerOptions, Optional<BuiltTowerMenu> builtTower) {

    public SpotMenuModel {
        towerOptions = List.copyOf(towerOptions);
    }

    /** The menu for the clicked tile, empty unless the tile is a build spot; the strategy is the tower's. */
    public static Optional<SpotMenuModel> forTile(
            MapLayout map, DefenseMatch match, GridPosition tile, TargetStrategyKind strategy) {
        if (!map.contains(tile) || map.tileAt(tile) != TileType.BUILD) {
            return Optional.empty();
        }
        return Optional.of(match.towerAt(tile)
                .map(tower -> new SpotMenuModel(tile, List.of(), Optional.of(BuiltTowerMenu.of(tower, match, strategy))))
                .orElseGet(() -> new SpotMenuModel(tile, towerOptions(match), Optional.empty())));
    }

    private static List<SpotOption> towerOptions(DefenseMatch match) {
        return Arrays.stream(TowerKind.values())
                .map(kind -> new SpotOption(kind, kind.cost(), match.bits().canAfford(kind.cost())))
                .toList();
    }
}
