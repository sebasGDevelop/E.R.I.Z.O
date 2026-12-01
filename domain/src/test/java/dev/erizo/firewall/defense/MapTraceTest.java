package dev.erizo.firewall.defense;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.erizo.firewall.content.MapDefinition;
import dev.erizo.firewall.shared.GridPosition;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class MapTraceTest {

    private static final List<String> STRAIGHT_CABLE = List.of(
            "############",
            "S..........N",
            "BBBBBBBBBBBB",
            "############",
            "############",
            "############",
            "############",
            "############");

    private static final List<String> WINDING_CABLE = List.of(
            "############",
            "S...########",
            "###.########",
            "###.....####",
            "BBBBBBB.####",
            "#######...N#",
            "############",
            "############");

    private static MapDefinition map(List<String> rows) {
        return new MapDefinition("test-grove", "Test Grove", rows);
    }

    private static List<String> withTile(int x, int y, char symbol) {
        List<String> rows = new ArrayList<>(STRAIGHT_CABLE);
        StringBuilder row = new StringBuilder(rows.get(y));
        row.setCharAt(x, symbol);
        rows.set(y, row.toString());
        return rows;
    }

    private static List<String> withRow(int y, String row) {
        List<String> rows = new ArrayList<>(STRAIGHT_CABLE);
        rows.set(y, row);
        return rows;
    }

    private static boolean areNeighbors(GridPosition a, GridPosition b) {
        return Math.abs(a.x() - b.x()) + Math.abs(a.y() - b.y()) == 1;
    }

    @Test
    void of_validMap_buildsTheTileGrid() {
        MapLayout layout = MapTrace.of(map(STRAIGHT_CABLE)).layout();

        assertThat(layout.tileAt(new GridPosition(4, 2))).isEqualTo(TileType.BUILD);
    }

    @Test
    void of_validMap_tracesThePathFromSpawnToNode() {
        EnemyPath path = MapTrace.of(map(STRAIGHT_CABLE)).path();

        assertThat(List.of(path.spawn(), path.node()))
                .containsExactly(new GridPosition(0, 1), new GridPosition(11, 1));
    }

    @Test
    void of_validMap_walksEveryPathTile() {
        EnemyPath path = MapTrace.of(map(STRAIGHT_CABLE)).path();

        assertThat(path.length()).isEqualTo(11.0);
    }

    @Test
    void of_windingMap_movesOneTileAtATime() {
        EnemyPath path = MapTrace.of(map(WINDING_CABLE)).path();

        List<Boolean> stepsAreAdjacent = IntStream.range(1, (int) path.length() + 1)
                .mapToObj(distance -> areNeighbors(path.positionAt(distance - 1), path.positionAt(distance)))
                .toList();

        assertThat(stepsAreAdjacent).containsOnly(true);
    }

    @Test
    void of_tooFewRows_isRejectedNamingTheRowCount() {
        assertThatThrownBy(() -> MapTrace.of(map(STRAIGHT_CABLE.subList(0, 7))))
                .isInstanceOf(InvalidMapException.class)
                .hasMessage("Map test-grove: must have exactly 8 rows, found 7");
    }

    @Test
    void of_shortRow_isRejectedNamingTheRow() {
        assertThatThrownBy(() -> MapTrace.of(map(withRow(3, "###########"))))
                .isInstanceOf(InvalidMapException.class)
                .hasMessage("Map test-grove: row 3 must have exactly 12 tiles");
    }

    @Test
    void of_missingRow_isRejectedNamingTheRow() {
        assertThatThrownBy(() -> MapTrace.of(map(withRow(5, null))))
                .isInstanceOf(InvalidMapException.class)
                .hasMessage("Map test-grove: row 5 must have exactly 12 tiles");
    }

    @Test
    void of_unknownTile_isRejectedNamingTheTile() {
        assertThatThrownBy(() -> MapTrace.of(map(withTile(3, 4, 'X'))))
                .isInstanceOf(InvalidMapException.class)
                .hasMessage("Map test-grove: unknown tile 'X' at (3, 4)");
    }

    @Test
    void of_branchingPath_isRejectedAtTheFork() {
        assertThatThrownBy(() -> MapTrace.of(map(withTile(5, 2, '.'))))
                .isInstanceOf(InvalidMapException.class)
                .hasMessage("Map test-grove: path at (5, 1) must continue to exactly one tile");
    }

    @Test
    void of_brokenPath_isRejectedAtTheDeadEnd() {
        assertThatThrownBy(() -> MapTrace.of(map(withTile(6, 1, '#'))))
                .isInstanceOf(InvalidMapException.class)
                .hasMessage("Map test-grove: path at (5, 1) must continue to exactly one tile");
    }

    @Test
    void of_pathTileOffThePath_isRejectedNamingTheTile() {
        assertThatThrownBy(() -> MapTrace.of(map(withTile(5, 5, '.'))))
                .isInstanceOf(InvalidMapException.class)
                .hasMessage("Map test-grove: PATH tile at (5, 5) is not on the path from SPAWN to NODE");
    }

    @Test
    void of_twoSpawns_isRejected() {
        assertThatThrownBy(() -> MapTrace.of(map(withTile(0, 4, 'S'))))
                .isInstanceOf(InvalidMapException.class)
                .hasMessage("Map test-grove: must have exactly one SPAWN tile, found 2");
    }

    @Test
    void of_noNode_isRejected() {
        assertThatThrownBy(() -> MapTrace.of(map(withTile(11, 1, '#'))))
                .isInstanceOf(InvalidMapException.class)
                .hasMessage("Map test-grove: must have exactly one NODE tile, found 0");
    }

    @Test
    void of_noBuildSpots_isRejected() {
        assertThatThrownBy(() -> MapTrace.of(map(withRow(2, "############"))))
                .isInstanceOf(InvalidMapException.class)
                .hasMessage("Map test-grove: has no build spots");
    }
}
