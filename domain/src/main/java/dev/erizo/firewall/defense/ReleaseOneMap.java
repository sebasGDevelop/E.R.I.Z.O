package dev.erizo.firewall.defense;

import dev.erizo.firewall.shared.GridPosition;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** The Release 1 map, Treehouse Grove: a winding cable from the spawn to the Central Node. */
public final class ReleaseOneMap {

    public static final String NAME = "Treehouse Grove";

    private static final List<String> ROWS = List.of(
            "#BBBBBB##BB#",
            "S....BBBBBB#",
            "#BBB.BBB...B",
            "##BB.BBB.B.B",
            "##BB.BBB.B.B",
            "#BBB.....B.B",
            "#BBBBBBBBB.N",
            "####BBBB####");

    private static final Map<Character, TileType> TILES = Map.of(
            '.', TileType.PATH,
            'B', TileType.BUILD,
            '#', TileType.BLOCKED,
            'S', TileType.SPAWN,
            'N', TileType.NODE);

    private static final List<GridPosition> NEIGHBOR_OFFSETS = List.of(
            new GridPosition(1, 0), new GridPosition(-1, 0), new GridPosition(0, 1), new GridPosition(0, -1));

    private ReleaseOneMap() {
    }

    /** The map's tile grid. */
    public static MapLayout layout() {
        return MapLayout.fromRows(ROWS.stream().map(ReleaseOneMap::readRow).toList());
    }

    /** The path enemies walk, traced along the cable tiles from the spawn to the node. */
    public static EnemyPath path() {
        MapLayout map = layout();
        List<GridPosition> steps = new ArrayList<>();
        GridPosition current = find(map, TileType.SPAWN);
        steps.add(current);
        while (map.tileAt(current) != TileType.NODE) {
            current = nextStep(map, steps, current);
            steps.add(current);
        }
        return EnemyPath.over(map, steps);
    }

    private static List<TileType> readRow(String row) {
        return row.chars().mapToObj(cell -> TILES.get((char) cell)).toList();
    }

    private static GridPosition find(MapLayout map, TileType type) {
        for (int y = 0; y < map.height(); y++) {
            for (int x = 0; x < map.width(); x++) {
                if (map.tileAt(new GridPosition(x, y)) == type) {
                    return new GridPosition(x, y);
                }
            }
        }
        throw new InvalidMapException("Map has no " + type + " tile");
    }

    private static GridPosition nextStep(MapLayout map, List<GridPosition> visited, GridPosition from) {
        List<GridPosition> options = NEIGHBOR_OFFSETS.stream()
                .map(offset -> new GridPosition(from.x() + offset.x(), from.y() + offset.y()))
                .filter(map::contains)
                .filter(cell -> isWalkable(map.tileAt(cell)))
                .filter(cell -> !visited.contains(cell))
                .toList();
        if (options.size() != 1) {
            throw new InvalidMapException("Path at " + from + " must continue to exactly one tile");
        }
        return options.get(0);
    }

    private static boolean isWalkable(TileType type) {
        return type == TileType.PATH || type == TileType.NODE;
    }
}
