package dev.erizo.firewall.client.screen;

import com.badlogic.gdx.scenes.scene2d.ui.Table;
import dev.erizo.firewall.content.MapDefinition;
import java.util.List;
import java.util.function.Consumer;

/** Picks the map to defend from every map the content provides. */
public final class MapSelectScreen extends StageScreen {

    private final ScreenFlow flow;
    private final List<MapDefinition> maps;
    private final Consumer<MapDefinition> onChoose;

    public MapSelectScreen(UiStyles styles, ScreenFlow flow, List<MapDefinition> maps,
            Consumer<MapDefinition> onChoose) {
        super(styles);
        this.flow = flow;
        this.maps = List.copyOf(maps);
        this.onChoose = onChoose;
    }

    @Override
    void build(Table column) {
        column.add(styles.title("Choose a map")).padBottom(PAD * 3).row();
        for (MapDefinition map : maps) {
            column.add(button(map.name(), () -> deploy(map))).width(BUTTON_WIDTH).pad(PAD / 2f).row();
        }
        column.add(button("Back", flow::returnToHeadquarters)).width(BUTTON_WIDTH).padTop(PAD * 2);
    }

    private void deploy(MapDefinition map) {
        onChoose.accept(map);
        flow.advance();
    }
}
