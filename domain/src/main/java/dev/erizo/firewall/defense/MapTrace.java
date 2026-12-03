package dev.erizo.firewall.defense;

import dev.erizo.firewall.content.MapDefinition;
import dev.erizo.firewall.content.PropPlacement;
import dev.erizo.firewall.shared.GridPosition;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Reads a map definition into its tile grid and the path traced along it from SPAWN to NODE. */
public final class MapTrace {

    private static final Map<Character, TileType> TILES = Map.of(
            '.', TileType.PATH,
            'B', TileType.BUILD,
            '#', TileType.BLOCKED,
            'S', TileType.SPAWN,
            'N', TileType.NODE);
    private static final List<GridPosition> NEIGHBOR_OFFSETS = List.of(
            new GridPosition(1, 0), new GridPosition(-1, 0), new GridPosition(0, 1), new GridPosition(0, -1));
    private static final double BUILD_SPOT_MAX_PATH_DISTANCE = 2.0;

    private final String mapId;
    private final MapLayout layout;
    private final EnemyPath path;

    private MapTrace(MapDefinition definition) {
        this.mapId = definition.id();
        this.layout = MapLayout.fromRows(readRows(definition.rows()));
        requireBuildSpots();
        GridPosition spawn = onlyTile(TileType.SPAWN);
        onlyTile(TileType.NODE);
        List<GridPosition> steps = traceFrom(spawn);
        requireEveryPathTileOn(steps);
        requireBuildSpotsNearPath(steps);
        requireStartingBits(definition.startingBits());
        requirePropsOnScenery(definition.props());
        this.path = EnemyPath.over(layout, steps);
    }

    /** Traces a map, rejecting a wrong size, an unknown tile, no build spots or anything but one path. */
    public static MapTrace of(MapDefinition definition) {
        return new MapTrace(definition);
    }

    public MapLayout layout() {
        return layout;
    }

    public EnemyPath path() {
        return path;
    }

    private List<List<TileType>> readRows(List<String> rows) {
        if (rows.size() != MapLayout.HEIGHT) {
            throw invalid("must have exactly " + MapLayout.HEIGHT + " rows, found " + rows.size());
        }
        List<List<TileType>> grid = new ArrayList<>();
        for (int y = 0; y < rows.size(); y++) {
            grid.add(readRow(rows.get(y), y));
        }
        return grid;
    }

    private List<TileType> readRow(String row, int y) {
        if (row == null || row.length() != MapLayout.WIDTH) {
            throw invalid("row " + y + " must have exactly " + MapLayout.WIDTH + " tiles");
        }
        List<TileType> tiles = new ArrayList<>();
        for (int x = 0; x < row.length(); x++) {
            tiles.add(readTile(row.charAt(x), x, y));
        }
        return tiles;
    }

    private TileType readTile(char symbol, int x, int y) {
        TileType tile = TILES.get(symbol);
        if (tile == null) {
            throw invalid("unknown tile '" + symbol + "' at " + format(new GridPosition(x, y)));
        }
        return tile;
    }

    private void requireBuildSpots() {
        if (tilesOfType(TileType.BUILD).isEmpty()) {
            throw invalid("has no build spots");
        }
    }

    private void requireBuildSpotsNearPath(List<GridPosition> steps) {
        tilesOfType(TileType.BUILD).stream()
                .filter(spot -> distanceToNearest(spot, steps) > BUILD_SPOT_MAX_PATH_DISTANCE)
                .findFirst()
                .ifPresent(spot -> {
                    throw invalid("build spot at " + format(spot) + " is more than 2 tiles from the path");
                });
    }

    private void requireStartingBits(int startingBits) {
        int cheapest = TowerKind.SPIKE_WALL.cost();
        if (startingBits < cheapest) {
            throw invalid("starting bits " + startingBits + " cannot afford the cheapest tower (" + cheapest + ")");
        }
    }

    private void requirePropsOnScenery(List<PropPlacement> props) {
        props.stream()
                .filter(prop -> !isScenery(prop.position()))
                .findFirst()
                .ifPresent(prop -> {
                    throw invalid("prop " + prop.modelId() + " at " + format(prop.position())
                            + " must sit on a scenery tile");
                });
    }

    private boolean isScenery(GridPosition position) {
        return layout.contains(position) && layout.tileAt(position) == TileType.BLOCKED;
    }

    private static double distanceToNearest(GridPosition spot, List<GridPosition> steps) {
        return steps.stream().mapToDouble(spot::distanceTo).min().orElse(Double.MAX_VALUE);
    }

    private GridPosition onlyTile(TileType type) {
        List<GridPosition> found = tilesOfType(type);
        if (found.size() != 1) {
            throw invalid("must have exactly one " + type + " tile, found " + found.size());
        }
        return found.get(0);
    }

    private List<GridPosition> traceFrom(GridPosition spawn) {
        List<GridPosition> steps = new ArrayList<>();
        GridPosition current = spawn;
        steps.add(current);
        while (layout.tileAt(current) != TileType.NODE) {
            current = nextStep(steps, current);
            steps.add(current);
        }
        return steps;
    }

    private GridPosition nextStep(List<GridPosition> visited, GridPosition from) {
        List<GridPosition> options = NEIGHBOR_OFFSETS.stream()
                .map(offset -> new GridPosition(from.x() + offset.x(), from.y() + offset.y()))
                .filter(layout::contains)
                .filter(cell -> isWalkable(layout.tileAt(cell)))
                .filter(cell -> !visited.contains(cell))
                .toList();
        if (options.size() != 1) {
            throw invalid("path at " + format(from) + " must continue to exactly one tile");
        }
        return options.get(0);
    }

    private void requireEveryPathTileOn(List<GridPosition> steps) {
        tilesOfType(TileType.PATH).stream()
                .filter(tile -> !steps.contains(tile))
                .findFirst()
                .ifPresent(stray -> {
                    throw invalid("PATH tile at " + format(stray) + " is not on the path from SPAWN to NODE");
                });
    }

    private List<GridPosition> tilesOfType(TileType type) {
        List<GridPosition> found = new ArrayList<>();
        for (int y = 0; y < layout.height(); y++) {
            for (int x = 0; x < layout.width(); x++) {
                if (layout.tileAt(new GridPosition(x, y)) == type) {
                    found.add(new GridPosition(x, y));
                }
            }
        }
        return found;
    }

    private InvalidMapException invalid(String problem) {
        return new InvalidMapException("Map " + mapId + ": " + problem);
    }

    private static boolean isWalkable(TileType type) {
        return type == TileType.PATH || type == TileType.NODE;
    }

    private static String format(GridPosition position) {
        return "(" + position.x() + ", " + position.y() + ")";
    }
}
