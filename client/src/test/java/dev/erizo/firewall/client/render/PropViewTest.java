package dev.erizo.firewall.client.render;

import static org.assertj.core.api.Assertions.assertThat;

import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g3d.Model;
import dev.erizo.firewall.client.assets.AssetCatalog;
import dev.erizo.firewall.content.PropPlacement;
import dev.erizo.firewall.shared.GridPosition;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class PropViewTest {

    private final RecordingCatalog catalog = new RecordingCatalog();

    @Test
    void new_buildsOneInstancePerPlacement() {
        PropView view = new PropView(
                List.of(
                        new PropPlacement("prop.fern", new GridPosition(1, 2), 0),
                        new PropPlacement("prop.stump", new GridPosition(3, 4), 1)),
                "treehouse-grove",
                catalog);

        assertThat(view.count()).isEqualTo(2);
    }

    @Test
    void new_resolvesEachPropThroughTheTheme() {
        new PropView(List.of(new PropPlacement("prop.fern", new GridPosition(1, 2), 0)), "root-cellar", catalog);

        assertThat(catalog.themes).containsExactly("root-cellar");
    }

    @Test
    void new_withNoProps_buildsNothing() {
        assertThat(new PropView(List.of(), "root-cellar", catalog).count()).isZero();
    }

    private static final class RecordingCatalog implements AssetCatalog {

        private final List<String> themes = new ArrayList<>();
        private final Model emptyModel = new Model();

        @Override
        public Model model(String id) {
            return emptyModel;
        }

        @Override
        public Model model(String id, String theme) {
            themes.add(theme);
            return emptyModel;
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
