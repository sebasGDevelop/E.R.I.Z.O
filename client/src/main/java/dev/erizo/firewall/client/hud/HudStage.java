package dev.erizo.firewall.client.hud;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.Viewport;
import dev.erizo.firewall.client.assets.AssetCatalog;
import dev.erizo.firewall.client.screen.UiStyles;
import java.util.List;

/** The scene2d HUD: status bar and next wave preview along the top. */
public final class HudStage implements HudView, Disposable {

    private static final float ICON_SIZE = 32f;
    private static final float PAD = 8f;

    private final Stage stage;
    private final AssetCatalog catalog;
    private final UiStyles styles;
    private List<String> preview = List.of();
    private final Label.LabelStyle labelStyle;
    private final Label bits;
    private final Label integrity;
    private final Label wave;
    private final Label buildTime;
    private final TextButton callWave;
    private final Table top = new Table();
    private final Table nextWave = new Table();
    private final Table notice = new Table();
    private boolean teaching;
    private boolean readyToCall;
    private Runnable onPause = () -> { };
    private Runnable onGuide = () -> { };
    private Runnable onCallWave = () -> { };

    public HudStage(Viewport viewport, AssetCatalog catalog, UiStyles styles) {
        this.stage = new Stage(viewport);
        this.catalog = catalog;
        this.styles = styles;
        this.labelStyle = new Label.LabelStyle(catalog.font("font.body"), Color.WHITE);
        this.bits = new Label("", labelStyle);
        this.integrity = new Label("", labelStyle);
        this.wave = new Label("", labelStyle);
        this.buildTime = new Label("", labelStyle);
        this.callWave = styles.primary("");
        this.callWave.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                onCallWave.run();
            }
        });
        layout();
    }

    /** Sets what happens when the player presses the call-wave button. */
    public void onCallWave(Runnable action) {
        this.onCallWave = action;
    }

    public void tutorial(boolean active, boolean ready) {
        teaching = active;
        readyToCall = ready;
        callWave.setDisabled(active && !ready);
    }

    public TextButton waveButton() {
        return callWave;
    }

    public void onPause(Runnable action) {
        onPause = action;
    }

    public void onGuide(Runnable action) {
        onGuide = action;
    }

    public void announce(CollectionProgress progress) {
        if (notice.hasActions()) {
            return;
        }
        FieldEntry entry = progress.nextAnnouncement();
        if (entry == null) {
            return;
        }
        styles.options().play("sfx.ui.unlocked");
        notice.clearChildren();
        notice.add(styles.image(entry.icon)).size(52).padRight(8);
        Table copy = new Table();
        Label heading = styles.muted("Nueva ficha");
        heading.setFontScale(0.78f);
        copy.add(heading).left().row();
        copy.add(styles.accent(entry.name)).left();
        notice.add(copy);
        notice.setVisible(true);
        notice.addAction(Actions.sequence(Actions.alpha(0), Actions.fadeIn(0.15f),
                Actions.delay(2.3f), Actions.fadeOut(0.32f), Actions.hide()));
    }

    @Override
    public void showStatus(HudSnapshot snapshot) {
        bits.setText(String.valueOf(snapshot.bits()));
        integrity.setText(String.valueOf(snapshot.nodeIntegrity()));
        wave.setText("Oleada " + snapshot.waveNumber() + "/" + snapshot.totalWaves());
        buildTime.setText(snapshot.isBuilding() && !teaching ? "    Prepara  " + snapshot.buildSecondsRemaining() + "s" : "");
        snapshot.callOffer().ifPresentOrElse(
                offer -> {
                    String bonus = offer.bonusBits() > 0 ? "  +" + offer.bonusBits() : "";
                    callWave.setText("Adelantar " + offer.waveNumber() + bonus);
                    showCallButton(!teaching || readyToCall);
                },
                () -> showCallButton(false));
        showNextWave(snapshot.nextWaveIconIds());
    }

    private void showCallButton(boolean visible) {
        if (visible != callWave.isVisible()) {
            callWave.setVisible(visible);
            top.getCell(callWave).width(visible ? 206 : 0).padLeft(visible ? 12 : 0);
            top.invalidateHierarchy();
        }
    }

    /** Advances and draws the HUD on top of the 3D scene. */
    public void render(float deltaSeconds) {
        stage.act(deltaSeconds);
        stage.draw();
    }

    /** The stage, so a screen can route input to the HUD. */
    public Stage stage() {
        return stage;
    }

    private void layout() {
        Table root = new Table();
        root.setFillParent(true);
        root.top().pad(14);
        nextWave.setBackground(styles.panel(UiStyles.DARK));
        nextWave.pad(8, 16, 8, 8);
        nextWave.setVisible(false);
        TextButton pause = styles.button("");
        pause.clearChildren();
        pause.pad(0);
        pause.add(styles.image("icon.pause")).size(30);
        pause.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                onPause.run();
            }
        });
        top.add(pause).size(52).padRight(9);
        top.add(statusBar()).left();
        top.add(nextWave).expandX().right();
        top.add(callWave).width(206).height(52).padLeft(12);
        root.add(top).growX().colspan(3).row();
        TextButton guide = styles.button("Enciclopedia");
        guide.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                onGuide.run();
            }
        });
        notice.setBackground(styles.panel(UiStyles.DARK));
        notice.setTouchable(Touchable.disabled);
        notice.pad(6, 14, 8, 14);
        notice.setVisible(false);
        root.add().expand();
        root.add(notice).bottom().right().padRight(8);
        root.add(guide).size(180, 48).bottom().right();
        stage.addActor(root);
    }

    private Table statusBar() {
        Table bar = new Table();
        bar.setBackground(styles.panel(UiStyles.DARK));
        bar.pad(10, 18, 10, 18);
        bar.add(icon(IconIds.BITS)).size(ICON_SIZE).padRight(PAD);
        bar.add(bits).padRight(PAD * 3);
        bar.add(icon(IconIds.NODE_INTEGRITY)).size(ICON_SIZE).padRight(PAD);
        bar.add(integrity).padRight(PAD * 3);
        bar.add(icon(IconIds.WAVE)).size(ICON_SIZE).padRight(PAD);
        bar.add(wave);
        bar.add(buildTime);
        return bar;
    }

    private void showNextWave(List<String> iconIds) {
        if (preview.equals(iconIds)) {
            return;
        }
        preview = List.copyOf(iconIds);
        nextWave.setVisible(!iconIds.isEmpty());
        nextWave.clearChildren();
        nextWave.add(styles.muted("Próxima")).padRight(PAD);
        for (String iconId : iconIds) {
            nextWave.add(icon(iconId)).size(40).padRight(PAD);
        }
    }

    private Image icon(String iconId) {
        return new Image(catalog.icon(iconId));
    }

    @Override
    public void dispose() {
        stage.dispose();
    }
}
