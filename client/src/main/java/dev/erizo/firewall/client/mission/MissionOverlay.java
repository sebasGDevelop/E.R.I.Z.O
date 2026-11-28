package dev.erizo.firewall.client.mission;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.Viewport;
import dev.erizo.firewall.application.PlayMissionUseCase;
import dev.erizo.firewall.client.text.MissionPresenter;
import dev.erizo.firewall.client.text.MissionView;
import dev.erizo.firewall.missions.Mission;
import dev.erizo.firewall.missions.MissionResult;
import java.util.List;
import java.util.function.Consumer;

/** The 2D spy mission panel drawn over the paused defense: question, options, then the outcome. */
public final class MissionOverlay implements MissionView, Disposable {

    private static final float PAD = 12f;
    private static final float PANEL_WIDTH = 560f;

    private final Stage stage;
    private final MissionPresenter presenter;
    private final Consumer<MissionResult> onClosed;
    private final Label.LabelStyle labelStyle;
    private final TextButton.TextButtonStyle buttonStyle;
    private final Table panel = new Table();
    private Mission mission;
    private boolean open;

    public MissionOverlay(
            Viewport viewport,
            BitmapFont font,
            PlayMissionUseCase playMission,
            Consumer<MissionResult> onClosed) {
        this.stage = new Stage(viewport);
        this.presenter = new MissionPresenter(playMission, this);
        this.onClosed = onClosed;
        this.labelStyle = new Label.LabelStyle(font, Color.WHITE);
        this.buttonStyle = new TextButton.TextButtonStyle();
        this.buttonStyle.font = font;
        this.buttonStyle.fontColor = Color.WHITE;
        this.buttonStyle.overFontColor = Color.YELLOW;
        Table root = new Table();
        root.setFillParent(true);
        root.add(panel).width(PANEL_WIDTH);
        stage.addActor(root);
    }

    /** Opens the overlay on the given mission. */
    public void open(Mission offered) {
        this.mission = offered;
        this.open = true;
        presenter.present(offered);
    }

    @Override
    public void showMission(String prompt, List<String> options) {
        panel.clearChildren();
        panel.add(wrapped(prompt)).width(PANEL_WIDTH).padBottom(PAD).row();
        for (int index = 0; index < options.size(); index++) {
            int chosen = index;
            panel.add(button((index + 1) + ". " + options.get(index),
                    () -> presenter.answer(mission, chosen))).left().pad(PAD / 2f).row();
        }
    }

    @Override
    public void showOutcome(MissionResult result) {
        panel.clearChildren();
        panel.add(new Label(result.success() ? "Mission complete" : "Mission failed", labelStyle))
                .padBottom(PAD).row();
        panel.add(wrapped(result.explanation())).width(PANEL_WIDTH).padBottom(PAD).row();
        panel.add(button("Continue", () -> close(result)));
    }

    /** Whether the overlay is open, so the defense screen keeps the match paused. */
    public boolean isOpen() {
        return open;
    }

    /** Advances and draws the overlay on top of the paused scene. */
    public void render(float deltaSeconds) {
        if (open) {
            stage.act(deltaSeconds);
            stage.draw();
        }
    }

    /** The stage, so a screen can route input to the overlay while it is open. */
    public Stage stage() {
        return stage;
    }

    private void close(MissionResult result) {
        open = false;
        panel.clearChildren();
        onClosed.accept(result);
    }

    private Label wrapped(String text) {
        Label label = new Label(text, labelStyle);
        label.setWrap(true);
        return label;
    }

    private TextButton button(String text, Runnable action) {
        TextButton button = new TextButton(text, buttonStyle);
        button.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                action.run();
            }
        });
        return button;
    }

    @Override
    public void dispose() {
        stage.dispose();
    }
}
