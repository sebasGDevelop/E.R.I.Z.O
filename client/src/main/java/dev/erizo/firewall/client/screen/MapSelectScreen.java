package dev.erizo.firewall.client.screen;

import com.badlogic.gdx.scenes.scene2d.ui.Table;

/** Picks the map to defend; Release 1 has a single map. */
public final class MapSelectScreen extends StageScreen {

    private final ScreenFlow flow;
    private final String mapName;
    private final int totalWaves;

    public MapSelectScreen(UiStyles styles, ScreenFlow flow, String mapName, int totalWaves) {
        super(styles);
        this.flow = flow;
        this.mapName = mapName;
        this.totalWaves = totalWaves;
    }

    @Override
    void build(Table column) {
        column.add(styles.title("Choose a map")).padBottom(PAD * 3).row();
        column.add(styles.body(mapName)).padBottom(PAD / 2f).row();
        column.add(styles.body(totalWaves + " waves to the Central Node")).padBottom(PAD * 3).row();
        column.add(button("Deploy", flow::advance)).width(BUTTON_WIDTH).pad(PAD / 2f).row();
        column.add(button("Back", flow::returnToHeadquarters)).width(BUTTON_WIDTH).pad(PAD / 2f);
    }
}
