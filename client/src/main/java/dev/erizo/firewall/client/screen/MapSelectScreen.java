package dev.erizo.firewall.client.screen;

import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import dev.erizo.firewall.application.LevelSummary;
import dev.erizo.firewall.client.assets.AssetCatalog;
import dev.erizo.firewall.client.hud.IconIds;
import java.util.List;
import java.util.function.Consumer;

/** Picks the level to defend: one card per level, in difficulty order, each playable from the start. */
public final class MapSelectScreen extends StageScreen {

    private static final float THUMBNAIL_WIDTH = 256f;
    private static final float THUMBNAIL_HEIGHT = 128f;
    private static final float CARD_WIDTH = 300f;

    private final ScreenFlow flow;
    private final AssetCatalog catalog;
    private final List<LevelSummary> levels;
    private final Consumer<String> onChoose;

    public MapSelectScreen(UiStyles styles, ScreenFlow flow, AssetCatalog catalog, List<LevelSummary> levels,
            Consumer<String> onChoose) {
        super(styles);
        this.flow = flow;
        this.catalog = catalog;
        this.levels = List.copyOf(levels);
        this.onChoose = onChoose;
    }

    @Override
    void build(Table column) {
        column.add(styles.title("Choose a level")).padBottom(PAD * 3).row();
        for (LevelSummary level : levels) {
            column.add(card(level)).width(CARD_WIDTH).pad(PAD / 2f).row();
        }
        column.add(button("Back", flow::returnToHeadquarters)).width(BUTTON_WIDTH).padTop(PAD * 2);
    }

    private TextButton card(LevelSummary level) {
        TextButton button = button("", () -> deploy(level));
        button.clearChildren();
        button.add(new Image(catalog.icon(IconIds.mapThumbnail(level.id()))))
                .size(THUMBNAIL_WIDTH, THUMBNAIL_HEIGHT).padBottom(PAD / 2f).row();
        button.add(styles.body(level.name())).row();
        button.add(styles.muted(difficultyLabel(level) + "  -  " + level.waveCount() + " waves"));
        return button;
    }

    private static String difficultyLabel(LevelSummary level) {
        String name = level.difficulty().name();
        return name.charAt(0) + name.substring(1).toLowerCase();
    }

    private void deploy(LevelSummary level) {
        onChoose.accept(level.id());
        flow.advance();
    }
}
