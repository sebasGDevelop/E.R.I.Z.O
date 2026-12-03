package dev.erizo.firewall.infrastructure.content;

import static org.assertj.core.api.Assertions.assertThat;

import dev.erizo.firewall.content.Difficulty;
import dev.erizo.firewall.defense.EnemyPath;
import dev.erizo.firewall.defense.MapLayout;
import dev.erizo.firewall.defense.MapTrace;
import dev.erizo.firewall.defense.TileType;
import dev.erizo.firewall.shared.GridPosition;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class RootCellarMapTest {

    private static final double MAX_SPOT_DISTANCE = 2.0;

    private final MapTrace trace = MapTrace.of(new JsonContentSource().map("root-cellar"));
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
    void name_isRootCellar() {
        assertThat(new JsonContentSource().map("root-cellar").name()).isEqualTo("Root Cellar");
    }

    @Test
    void difficulty_isMedium() {
        assertThat(new JsonContentSource().map("root-cellar").difficulty()).isEqualTo(Difficulty.MEDIUM);
    }

    @Test
    void startingBits_areOneHundredAndTwenty() {
        assertThat(new JsonContentSource().map("root-cellar").startingBits()).isEqualTo(120);
    }

    @Test
    void path_isBetweenTwentySixAndThirtyTilesLong() {
        assertThat(path.length()).isBetween(26.0, 30.0);
    }

    @Test
    void layout_hasExactlyNineBuildSpots() {
        assertThat(tilesOfType(TileType.BUILD)).hasSize(9);
    }

    @Test
    void layout_placesEveryBuildSpotWithinTwoTilesOfThePath() {
        assertThat(tilesOfType(TileType.BUILD))
                .allMatch(spot -> distanceToPath(spot) <= MAX_SPOT_DISTANCE);
    }
}
