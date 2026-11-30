package dev.erizo.firewall.defense;

import static org.assertj.core.api.Assertions.assertThat;

import dev.erizo.firewall.shared.GridPosition;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class ReleaseOneMapTest {

    private final MapLayout map = ReleaseOneMap.layout();
    private final EnemyPath path = ReleaseOneMap.path();

    private List<GridPosition> pathCells() {
        List<GridPosition> cells = new ArrayList<>();
        for (int distance = 0; distance <= (int) path.length(); distance++) {
            cells.add(path.positionAt(distance));
        }
        return cells;
    }

    private Set<GridPosition> tilesOfType(TileType type) {
        Set<GridPosition> found = new HashSet<>();
        for (int y = 0; y < map.height(); y++) {
            for (int x = 0; x < map.width(); x++) {
                if (map.tileAt(new GridPosition(x, y)) == type) {
                    found.add(new GridPosition(x, y));
                }
            }
        }
        return found;
    }

    private static boolean areNeighbors(GridPosition a, GridPosition b) {
        return Math.abs(a.x() - b.x()) + Math.abs(a.y() - b.y()) == 1;
    }

    @Test
    void layout_isTwelveByEight() {
        assertThat(List.of(map.width(), map.height())).containsExactly(12, 8);
    }

    @Test
    void layout_hasExactlyOneSpawn() {
        assertThat(tilesOfType(TileType.SPAWN)).containsExactly(new GridPosition(0, 1));
    }

    @Test
    void layout_hasExactlyOneNode() {
        assertThat(tilesOfType(TileType.NODE)).containsExactly(new GridPosition(11, 6));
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
    void path_movesOneTileAtATime() {
        List<GridPosition> cells = pathCells();

        List<Boolean> stepsAreAdjacent = IntStream.range(1, cells.size())
                .mapToObj(index -> areNeighbors(cells.get(index - 1), cells.get(index)))
                .toList();

        assertThat(stepsAreAdjacent).containsOnly(true);
    }

    @Test
    void path_coversEveryCableTile() {
        Set<GridPosition> walked = new HashSet<>(pathCells());

        assertThat(walked).containsAll(tilesOfType(TileType.PATH));
    }

    @Test
    void layout_leavesBuildTilesNextToThePath() {
        long buildTilesTouchingPath = tilesOfType(TileType.BUILD).stream()
                .filter(build -> pathCells().stream().anyMatch(cell -> areNeighbors(cell, build)))
                .count();

        assertThat(buildTilesTouchingPath).isGreaterThanOrEqualTo(20);
    }
}
