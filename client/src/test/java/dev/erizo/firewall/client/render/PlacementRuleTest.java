package dev.erizo.firewall.client.render;

import static org.assertj.core.api.Assertions.assertThat;

import dev.erizo.firewall.defense.MapLayout;
import dev.erizo.firewall.defense.TileType;
import dev.erizo.firewall.shared.GridPosition;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class PlacementRuleTest {

    private static MapLayout mapWithPathRowAndBuildElsewhere() {
        List<List<TileType>> rows = new ArrayList<>();
        for (int y = 0; y < MapLayout.HEIGHT; y++) {
            rows.add(new ArrayList<>(Collections.nCopies(MapLayout.WIDTH, TileType.BUILD)));
        }
        for (int x = 0; x < MapLayout.WIDTH; x++) {
            rows.get(0).set(x, TileType.PATH);
        }
        return MapLayout.fromRows(rows);
    }

    private final PlacementRule rule = new PlacementRule(mapWithPathRowAndBuildElsewhere());

    @Test
    void canPlaceAt_freeBuildTile_isTrue() {
        boolean result = rule.canPlaceAt(new GridPosition(3, 2), Set.of());

        assertThat(result).isTrue();
    }

    @Test
    void canPlaceAt_pathTile_isFalse() {
        boolean result = rule.canPlaceAt(new GridPosition(3, 0), Set.of());

        assertThat(result).isFalse();
    }

    @Test
    void canPlaceAt_occupiedBuildTile_isFalse() {
        GridPosition tile = new GridPosition(3, 2);

        boolean result = rule.canPlaceAt(tile, Set.of(tile));

        assertThat(result).isFalse();
    }

    @Test
    void canPlaceAt_outsideTheMap_isFalse() {
        boolean result = rule.canPlaceAt(new GridPosition(-1, 2), Set.of());

        assertThat(result).isFalse();
    }
}
