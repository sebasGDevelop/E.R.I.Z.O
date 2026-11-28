package dev.erizo.firewall.client.render;

import static org.assertj.core.api.Assertions.assertThat;

import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.math.collision.Ray;
import dev.erizo.firewall.defense.MapLayout;
import dev.erizo.firewall.defense.TileType;
import dev.erizo.firewall.shared.GridPosition;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

class GroundPickerTest {

    private static MapLayout allBuildMap() {
        List<List<TileType>> rows = new ArrayList<>();
        for (int y = 0; y < MapLayout.HEIGHT; y++) {
            rows.add(new ArrayList<>(Collections.nCopies(MapLayout.WIDTH, TileType.BUILD)));
        }
        return MapLayout.fromRows(rows);
    }

    private final GroundPicker picker = new GroundPicker(allBuildMap());

    private static Ray ray(float ox, float oy, float oz, float dx, float dy, float dz) {
        return new Ray(new Vector3(ox, oy, oz), new Vector3(dx, dy, dz).nor());
    }

    @Test
    void tileUnder_rayStraightDown_hitsTheTileBelow() {
        assertThat(picker.tileUnder(ray(3f, 10f, 4f, 0f, -1f, 0f))).contains(new GridPosition(3, 4));
    }

    @Test
    void tileUnder_slantedRay_hitsWhereItMeetsTheGround() {
        assertThat(picker.tileUnder(ray(0f, 4f, 2f, 1f, -1f, 0f))).contains(new GridPosition(4, 2));
    }

    @Test
    void tileUnder_pointNearTileEdge_roundsToNearestTile() {
        assertThat(picker.tileUnder(ray(2.6f, 5f, 4.4f, 0f, -1f, 0f))).contains(new GridPosition(3, 4));
    }

    @Test
    void tileUnder_offTheMap_isEmpty() {
        assertThat(picker.tileUnder(ray(30f, 10f, 4f, 0f, -1f, 0f))).isEmpty();
    }

    @Test
    void tileUnder_rayParallelToGround_isEmpty() {
        assertThat(picker.tileUnder(ray(3f, 1f, 4f, 1f, 0f, 0f))).isEmpty();
    }

    @Test
    void tileUnder_rayPointingAwayFromGround_isEmpty() {
        assertThat(picker.tileUnder(ray(3f, 10f, 4f, 0f, 1f, 0f))).isEmpty();
    }
}
