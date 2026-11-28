package dev.erizo.firewall.client.render;

import static org.assertj.core.api.Assertions.assertThat;

import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g3d.Model;
import dev.erizo.firewall.client.assets.AssetCatalog;
import dev.erizo.firewall.defense.MapLayout;
import dev.erizo.firewall.defense.TileType;
import dev.erizo.firewall.defense.TowerKind;
import dev.erizo.firewall.shared.GridPosition;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;

class PlacementGhostTest {

    private static final GridPosition BUILD_TILE = new GridPosition(3, 2);
    private static final GridPosition PATH_TILE = new GridPosition(3, 0);

    private final PlacementGhost ghost = new PlacementGhost(new EmptyModelCatalog(), new PlacementRule(map()));

    private static MapLayout map() {
        List<List<TileType>> rows = new ArrayList<>();
        for (int y = 0; y < MapLayout.HEIGHT; y++) {
            rows.add(new ArrayList<>(Collections.nCopies(MapLayout.WIDTH, TileType.BUILD)));
        }
        for (int x = 0; x < MapLayout.WIDTH; x++) {
            rows.get(0).set(x, TileType.PATH);
        }
        return MapLayout.fromRows(rows);
    }

    @Test
    void placeableTile_overFreeBuildTile_isThatTile() {
        ghost.pick(TowerKind.SPIKE_WALL);

        ghost.hover(Optional.of(BUILD_TILE), Set.of());

        assertThat(ghost.placeableTile()).contains(BUILD_TILE);
    }

    @Test
    void placeableTile_overPathTile_isEmpty() {
        ghost.pick(TowerKind.SPIKE_WALL);

        ghost.hover(Optional.of(PATH_TILE), Set.of());

        assertThat(ghost.placeableTile()).isEmpty();
    }

    @Test
    void placeableTile_overOccupiedTile_isEmpty() {
        ghost.pick(TowerKind.SPIKE_WALL);

        ghost.hover(Optional.of(BUILD_TILE), Set.of(BUILD_TILE));

        assertThat(ghost.placeableTile()).isEmpty();
    }

    @Test
    void placeableTile_mouseOffTheMap_isEmpty() {
        ghost.pick(TowerKind.SPIKE_WALL);
        ghost.hover(Optional.of(BUILD_TILE), Set.of());

        ghost.hover(Optional.empty(), Set.of());

        assertThat(ghost.placeableTile()).isEmpty();
    }

    @Test
    void placeableTile_withoutPickedTower_isEmpty() {
        ghost.hover(Optional.of(BUILD_TILE), Set.of());

        assertThat(ghost.placeableTile()).isEmpty();
    }

    @Test
    void clear_stopsPlacing() {
        ghost.pick(TowerKind.HONEYPOT);
        ghost.hover(Optional.of(BUILD_TILE), Set.of());

        ghost.clear();

        assertThat(ghost.kind()).isEmpty();
    }

    private static final class EmptyModelCatalog implements AssetCatalog {

        @Override
        public Model model(String id) {
            return new Model();
        }

        @Override
        public TextureRegion icon(String id) {
            return null;
        }

        @Override
        public Sound sound(String id) {
            return null;
        }

        @Override
        public BitmapFont font(String id) {
            return null;
        }
    }
}
