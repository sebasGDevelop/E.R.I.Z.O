package dev.erizo.firewall.client.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

/** A full-screen 2D menu: a centered column of widgets over a plain background. */
abstract class StageScreen extends ScreenAdapter {

    static final float PAD = 12f;
    static final float BUTTON_WIDTH = 280f;

    private static final float BACKGROUND_RED = 0.06f;
    private static final float BACKGROUND_GREEN = 0.10f;
    private static final float BACKGROUND_BLUE = 0.12f;

    final UiStyles styles;
    private final Stage stage = new Stage(new ScreenViewport());

    StageScreen(UiStyles styles) {
        this.styles = styles;
    }

    /** Fills the centered column with this screen's widgets. */
    abstract void build(Table column);

    @Override
    public void show() {
        Table column = new Table();
        column.setFillParent(true);
        build(column);
        stage.addActor(column);
        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void render(float deltaSeconds) {
        Gdx.gl.glClearColor(BACKGROUND_RED, BACKGROUND_GREEN, BACKGROUND_BLUE, 1f);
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

    /** A filled button that runs the action when clicked. */
    TextButton button(String text, Runnable action) {
        TextButton button = styles.button(text);
        button.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                action.run();
            }
        });
        return button;
    }
}
