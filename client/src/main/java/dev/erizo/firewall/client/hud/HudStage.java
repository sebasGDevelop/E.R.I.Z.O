package dev.erizo.firewall.client.hud;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.ImageTextButton;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.Viewport;
import dev.erizo.firewall.client.assets.AssetCatalog;
import dev.erizo.firewall.defense.TowerKind;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** The scene2d HUD: status bar at the top, next wave preview and the tower shop at the bottom. */
public final class HudStage implements HudView, Disposable {

    private static final float ICON_SIZE = 32f;
    private static final float PAD = 8f;

    private final Stage stage;
    private final AssetCatalog catalog;
    private final Consumer<TowerKind> onTowerPicked;
    private final Label.LabelStyle labelStyle;
    private final Label bits;
    private final Label integrity;
    private final Label wave;
    private final Label buildTime;
    private final Table nextWave = new Table();
    private final Table shop = new Table();
    private final Map<TowerKind, ImageTextButton> shopButtons = new EnumMap<>(TowerKind.class);

    public HudStage(Viewport viewport, AssetCatalog catalog, Consumer<TowerKind> onTowerPicked) {
        this.stage = new Stage(viewport);
        this.catalog = catalog;
        this.onTowerPicked = onTowerPicked;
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

    @Override
    public void showShop(List<ShopEntry> entries) {
        for (ShopEntry entry : entries) {
            ImageTextButton button = shopButtons.computeIfAbsent(entry.kind(), kind -> addShopButton(entry));
            button.setText(entry.label());
            button.setDisabled(!entry.affordable());
        }
    }

    /** Advances and draws the HUD on top of the 3D scene. */
    public void render(float deltaSeconds) {
        stage.act(deltaSeconds);
        stage.draw();
    }

    /** The stage, so a screen can route input to the shop. */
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
        root.add(nextWave).left().pad(PAD).row();
        root.add().expand().row();
        root.add(shop).bottom().pad(PAD);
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

    private ImageTextButton addShopButton(ShopEntry entry) {
        ImageTextButton.ImageTextButtonStyle style = shopButtonStyle(entry.iconId());
        ImageTextButton button = new ImageTextButton(entry.label(), style);
        button.getImageCell().size(ICON_SIZE);
        button.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (!button.isDisabled()) {
                    onTowerPicked.accept(entry.kind());
                }
            }
        });
        shop.add(button).pad(PAD);
        return button;
    }

    private ImageTextButton.ImageTextButtonStyle shopButtonStyle(String iconId) {
        BitmapFont font = labelStyle.font;
        ImageTextButton.ImageTextButtonStyle style = new ImageTextButton.ImageTextButtonStyle();
        style.font = font;
        style.fontColor = Color.WHITE;
        style.disabledFontColor = Color.GRAY;
        style.imageUp = new TextureRegionDrawable(catalog.icon(iconId));
        return style;
    }

    private Image icon(String iconId) {
        return new Image(catalog.icon(iconId));
    }

    @Override
    public void dispose() {
        stage.dispose();
    }
}
