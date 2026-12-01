package dev.erizo.firewall.infrastructure.content;

import static org.assertj.core.api.Assertions.assertThat;

import dev.erizo.firewall.defense.EnemyPath;
import dev.erizo.firewall.defense.MapLayout;
import dev.erizo.firewall.defense.MapTrace;
import dev.erizo.firewall.defense.TileType;
import dev.erizo.firewall.shared.GridPosition;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class TreehouseGroveMapTest {

    private static final double MAX_SPOT_DISTANCE = 2.0;

    private final MapTrace trace = MapTrace.of(new JsonContentSource().map("treehouse-grove"));
    private final MapLayout map = trace.layout();
    private final EnemyPath path = trace.path();

    private List<GridPosition> pathCells() {
        return IntStream.rangeClosed(0, (int) path.length()).mapToObj(path::positionAt).toList();
    }

    private List<GridPosition> tilesOfType(TileType type) {
        List<GridPosition> found = new ArrayList<>();
        for (int y = 0; y < map.height(); y++) {
            for (int x = 0; x < map.width(); x++) {
                if (map.tileAt(new GridPosition(x, y)) == type) {
                    found.add(new GridPosition(x, y));
                }
            }
        }
        return found;
    }

    private double distanceToPath(GridPosition spot) {
        return pathCells().stream().mapToDouble(spot::distanceTo).min().orElseThrow();
    }

    @Test
    void name_isTreehouseGrove() {
        assertThat(new JsonContentSource().map("treehouse-grove").name()).isEqualTo("Treehouse Grove");
    }

    @Test
    void path_runsFromSpawnToNode() {
        assertThat(List.of(path.spawn(), path.node()))
                .containsExactly(new GridPosition(0, 1), new GridPosition(11, 6));
    }

    @Test
    void path_isTwentyTwoTilesLong() {
        assertThat(path.length()).isEqualTo(22.0);
    }

    @Test
    void layout_hasExactlyTenBuildSpots() {
        assertThat(tilesOfType(TileType.BUILD)).hasSize(10);
    }

    @Test
    void layout_placesEveryBuildSpotWithinTwoTilesOfThePath() {
        assertThat(tilesOfType(TileType.BUILD))
                .allMatch(spot -> distanceToPath(spot) <= MAX_SPOT_DISTANCE);
    }

    @Test
    void layout_makesEveryOtherNonPathTileScenery() {
        int pathTiles = pathCells().size();
        int buildSpots = tilesOfType(TileType.BUILD).size();

        assertThat(tilesOfType(TileType.BLOCKED)).hasSize(MapLayout.WIDTH * MapLayout.HEIGHT - pathTiles - buildSpots);
    }
}
