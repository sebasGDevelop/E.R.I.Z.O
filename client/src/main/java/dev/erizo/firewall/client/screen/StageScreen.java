package dev.erizo.firewall.client.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.viewport.ExtendViewport;

/** All menus share a garden backdrop and a center column. */
abstract class StageScreen extends ScreenAdapter {

    static final float PAD = 12f;
    static final float BUTTON_WIDTH = 280f;
    final UiStyles styles;
    private final Stage stage = new Stage(new ExtendViewport(1152, 648));

    StageScreen(UiStyles styles) {
        this.styles = styles;
    }

    abstract void build(Table column);

    void decorate(Table column) {
        column.setBackground(styles.panel(UiStyles.DARK));
        column.pad(28);
    }

    @Override
    public void show() {
        Image backdrop = styles.image("icon.garden");
        backdrop.setScaling(Scaling.fill);
        backdrop.setFillParent(true);
        stage.addActor(backdrop);
        Table root = new Table();
        root.setFillParent(true);
        Table column = new Table();
        decorate(column);
        root.add(column);
        stage.addActor(root);
        build(column);
        root.addAction(Actions.sequence(Actions.alpha(0), Actions.fadeIn(0.22f)));
        Gdx.input.setInputProcessor(stage);
    }

    void back() {
        // The title screen stays open until the player selects Salir.
    }

    @Override
    public void render(float deltaSeconds) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            back();
        }
        Gdx.gl.glClearColor(0.14f, 0.48f, 0.34f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(deltaSeconds);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void dispose() {
        stage.dispose();
    }

    TextButton button(String text, Runnable action) {
        return bind(styles.button(text), action);
    }

    TextButton bind(TextButton button, Runnable action) {
        button.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                action.run();
            }
        });
        return button;
    }
}
