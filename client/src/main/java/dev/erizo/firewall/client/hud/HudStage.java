package dev.erizo.firewall.client.hud;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.Viewport;
import dev.erizo.firewall.client.assets.AssetCatalog;
import java.util.List;

/** The scene2d HUD: status bar and next wave preview along the top. */
public final class HudStage implements HudView, Disposable {

    private static final float ICON_SIZE = 32f;
    private static final float PAD = 8f;

    private final Stage stage;
    private final AssetCatalog catalog;
    private final Label.LabelStyle labelStyle;
    private final Label bits;
    private final Label integrity;
    private final Label wave;
    private final Label buildTime;
    private final Table nextWave = new Table();

    public HudStage(Viewport viewport, AssetCatalog catalog) {
        this.stage = new Stage(viewport);
        this.catalog = catalog;
        this.labelStyle = new Label.LabelStyle(catalog.font("font.body"), Color.WHITE);
        this.bits = new Label("", labelStyle);
        this.integrity = new Label("", labelStyle);
        this.wave = new Label("", labelStyle);
        this.buildTime = new Label("", labelStyle);
        layout();
    }

    @Override
    public void showStatus(HudSnapshot snapshot) {
        bits.setText(String.valueOf(snapshot.bits()));
        integrity.setText(String.valueOf(snapshot.nodeIntegrity()));
        wave.setText(snapshot.waveLabel());
        buildTime.setText("Build " + snapshot.buildSecondsRemaining() + "s");
        buildTime.setVisible(snapshot.isBuilding());
        showNextWave(snapshot.nextWaveIconIds());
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

    /** Shows an extra panel along the right edge of the HUD. */
    public void addSidePanel(Actor panel) {
        Table side = new Table();
        side.setFillParent(true);
        side.right().padRight(PAD);
        side.add(panel);
        stage.addActor(side);
    }

    private void layout() {
        Table root = new Table();
        root.setFillParent(true);
        root.top();
        root.add(statusBar()).expandX().fillX().pad(PAD).row();
        root.add(nextWave).left().pad(PAD);
        stage.addActor(root);
    }

    private Table statusBar() {
        Table bar = new Table();
        bar.add(icon(IconIds.BITS)).size(ICON_SIZE).padRight(PAD);
        bar.add(bits).padRight(PAD * 3);
        bar.add(icon(IconIds.NODE_INTEGRITY)).size(ICON_SIZE).padRight(PAD);
        bar.add(integrity).padRight(PAD * 3);
        bar.add(icon(IconIds.WAVE)).size(ICON_SIZE).padRight(PAD);
        bar.add(wave).padRight(PAD * 3);
        bar.add(buildTime);
        return bar;
    }

    private void showNextWave(List<String> iconIds) {
        nextWave.clearChildren();
        nextWave.add(new Label("Next:", labelStyle)).padRight(PAD);
        for (String iconId : iconIds) {
            nextWave.add(icon(iconId)).size(ICON_SIZE).padRight(PAD);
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
