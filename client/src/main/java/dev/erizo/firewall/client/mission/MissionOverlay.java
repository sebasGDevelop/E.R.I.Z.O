package dev.erizo.firewall.client.mission;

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
import java.util.function.IntConsumer;

/** The 2D spy mission panel drawn over the paused defense: question, options, then the outcome. */
public final class MissionOverlay implements MissionView, Disposable {

    private static final float PAD = 12f;
    private static final float PANEL_WIDTH = 560f;

    private final Stage stage;
    private final MissionPresenter presenter;
    private final IntConsumer onAnswer;
    private final Consumer<MissionResult> onClosed;
    private final OverlayLook look;
    private final Table panel = new Table();
    private Mission mission;
    private boolean open;

    public MissionOverlay(
            Viewport viewport,
            OverlayLook look,
            PlayMissionUseCase playMission,
            IntConsumer onAnswer,
            Consumer<MissionResult> onClosed) {
        this.stage = new Stage(viewport);
        this.presenter = new MissionPresenter(playMission, this);
        this.look = look;
        this.onAnswer = onAnswer;
        this.onClosed = onClosed;
        panel.setBackground(look.panel());
        panel.pad(PAD * 2);
        Table root = new Table();
        root.setFillParent(true);
        root.setBackground(look.dim());
        root.add(panel).width(PANEL_WIDTH + PAD * 4);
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
            panel.add(button((index + 1) + ". " + options.get(index), () -> answer(chosen)))
                    .width(PANEL_WIDTH).pad(PAD / 2f).row();
        }
    }

    @Override
    public void showOutcome(MissionResult result) {
        panel.clearChildren();
        panel.add(new Label(outcomeTitle(result), look.text())).padBottom(PAD).row();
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

    private void answer(int chosenOption) {
        onAnswer.accept(chosenOption);
        presenter.answer(mission, chosenOption);
    }

    private void close(MissionResult result) {
        open = false;
        panel.clearChildren();
        onClosed.accept(result);
    }

    private static String outcomeTitle(MissionResult result) {
        if (result.success()) {
            return "Mission complete: +" + result.bitsReward() + " bits";
        }
        return "Mission failed: nothing lost";
    }

    private Label wrapped(String text) {
        Label label = new Label(text, look.text());
        label.setWrap(true);
        return label;
    }

    private TextButton button(String text, Runnable action) {
        TextButton button = new TextButton(text, look.button());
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
