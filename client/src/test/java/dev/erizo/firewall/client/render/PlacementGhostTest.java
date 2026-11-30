package dev.erizo.firewall.client.render;

import static org.assertj.core.api.Assertions.assertThat;

import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g3d.Model;
import dev.erizo.firewall.client.assets.AssetCatalog;
import dev.erizo.firewall.defense.TowerKind;
import dev.erizo.firewall.shared.GridPosition;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class PlacementGhostTest {

    private static final GridPosition VALID_TILE = new GridPosition(3, 2);
    private static final GridPosition INVALID_TILE = new GridPosition(3, 0);

    private final PlacementGhost ghost = new PlacementGhost(
            new EmptyModelCatalog(), (kind, tile) -> tile.equals(VALID_TILE));

    @Test
    void placeableTile_overValidTile_isThatTile() {
        ghost.pick(TowerKind.SPIKE_WALL);

        ghost.hover(Optional.of(VALID_TILE));

        assertThat(ghost.placeableTile()).contains(VALID_TILE);
    }

    @Test
    void placeableTile_overInvalidTile_isEmpty() {
        ghost.pick(TowerKind.SPIKE_WALL);

        ghost.hover(Optional.of(INVALID_TILE));

        assertThat(ghost.placeableTile()).isEmpty();
    }

    @Test
    void placeableTile_mouseOffTheMap_isEmpty() {
        ghost.pick(TowerKind.SPIKE_WALL);
        ghost.hover(Optional.of(VALID_TILE));

        ghost.hover(Optional.empty());

        assertThat(ghost.placeableTile()).isEmpty();
    }

    @Test
    void placeableTile_withoutPickedTower_isEmpty() {
        ghost.hover(Optional.of(VALID_TILE));

        assertThat(ghost.placeableTile()).isEmpty();
    }

    @Test
    void hover_asksThePlacementCheckForThePickedKind() {
        PlacementGhost honeypotOnly = new PlacementGhost(
                new EmptyModelCatalog(), (kind, tile) -> kind == TowerKind.HONEYPOT);
        honeypotOnly.pick(TowerKind.SPIKE_WALL);

        honeypotOnly.hover(Optional.of(VALID_TILE));

        assertThat(honeypotOnly.placeableTile()).isEmpty();
    }

    @Test
    void clear_stopsPlacing() {
        ghost.pick(TowerKind.HONEYPOT);
        ghost.hover(Optional.of(VALID_TILE));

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
