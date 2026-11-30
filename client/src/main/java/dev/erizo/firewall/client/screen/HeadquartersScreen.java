package dev.erizo.firewall.client.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.ui.Table;

/** The agency's headquarters: the game's title and the way into a match. */
public final class HeadquartersScreen extends StageScreen {

    private final ScreenFlow flow;

    public HeadquartersScreen(UiStyles styles, ScreenFlow flow) {
        super(styles);
        this.flow = flow;
    }

    @Override
    void build(Table column) {
        column.add(styles.title("Hedgehog Firewall")).padBottom(PAD).row();
        column.add(styles.body("E.R.I.Z.O. Headquarters")).padBottom(PAD * 4).row();
        column.add(button("Start a mission", flow::advance)).width(BUTTON_WIDTH).pad(PAD / 2f).row();
        column.add(button("Quit", Gdx.app::exit)).width(BUTTON_WIDTH).pad(PAD / 2f);
    }
}
