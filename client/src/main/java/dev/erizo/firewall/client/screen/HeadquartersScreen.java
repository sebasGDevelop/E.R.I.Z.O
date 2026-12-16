package dev.erizo.firewall.client.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import dev.erizo.firewall.client.hud.CollectionProgress;

public final class HeadquartersScreen extends StageScreen {

    private final ScreenFlow flow;

    private final CollectionProgress progress;

    public HeadquartersScreen(UiStyles styles, ScreenFlow flow, CollectionProgress progress) {
        super(styles);
        this.flow = flow;
        this.progress = progress;
    }

    @Override
    void decorate(Table column) {
        // Keep the landscape visible behind the title.
    }

    @Override
    void build(Table column) {
        Table toolbar = new Table();
        toolbar.setFillParent(true);
        toolbar.top().right().pad(16);
        toolbar.add(styles.options().controls(styles));
        column.getStage().addActor(toolbar);

        Image logo = styles.image("icon.logo");
        logo.setOrigin(365, 127);
        logo.setScale(0.85f);
        logo.addAction(Actions.scaleTo(1, 1, 0.5f, Interpolation.swingOut));
        column.add(logo).size(730, 255).row();

        Table cast = new Table();
        cast.add(character("tower.scanner-lens", 9)).size(211).padRight(-42).padBottom(35);
        cast.add(character("tower.spike-wall", 6)).size(242);
        Table actions = new Table();
        actions.add(bind(styles.primary("JUGAR"), flow::advance)).size(238, 64).row();
        actions.add(button("Enciclopedia", () -> showGuide(column))).size(238, 53).padTop(10).row();
        actions.add(button("Salir", Gdx.app::exit)).size(148, 44).padTop(10);
        cast.add(actions).width(264);
        cast.add(character("enemy.wormy", 8)).size(204).padRight(-14);
        cast.add(character("enemy.trojy", 12)).size(214).padBottom(56);
        column.add(cast).padTop(23).padBottom(10);
    }

    private void showGuide(Table column) {
        column.getStage().addActor(new FieldGuide(styles, progress, () -> { }));
    }

    private Image character(String id, float lift) {
        Image image = styles.image("icon." + id);
        image.addAction(Actions.forever(Actions.sequence(
                Actions.moveBy(0, lift, lift / 10f, Interpolation.sine),
                Actions.moveBy(0, -lift, lift / 10f, Interpolation.sine))));
        return image;
    }
}
