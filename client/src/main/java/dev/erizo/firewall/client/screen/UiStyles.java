package dev.erizo.firewall.client.screen;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Disposable;
import dev.erizo.firewall.client.assets.AssetCatalog;
import dev.erizo.firewall.client.mission.OverlayLook;

/** The shared text and button looks for every 2D screen, built from the catalog's fonts. */
public final class UiStyles implements Disposable {

    private static final Color BUTTON = new Color(0.16f, 0.32f, 0.30f, 1f);
    private static final Color BUTTON_OVER = new Color(0.22f, 0.45f, 0.42f, 1f);
    private static final Color BUTTON_DOWN = new Color(0.10f, 0.22f, 0.20f, 1f);
    private static final Color BUTTON_DISABLED = new Color(0.25f, 0.25f, 0.25f, 1f);
    private static final Color TRAINING_TAG = new Color(0.65f, 0.75f, 0.85f, 1f);
    private static final float TITLE_SCALE = 1.6f;
    private static final Color OVERLAY_PANEL = new Color(0.08f, 0.12f, 0.16f, 0.95f);
    private static final Color OVERLAY_DIM = new Color(0f, 0f, 0f, 0.45f);

    private final Texture pixel;
    private final Label.LabelStyle title;
    private final Label.LabelStyle body;
    private final Label.LabelStyle muted;
    private final TextButton.TextButtonStyle button;

    public UiStyles(AssetCatalog catalog) {
        this.pixel = whitePixel();
        BitmapFont titleFont = catalog.font("font.title");
        BitmapFont bodyFont = catalog.font("font.body");
        this.title = new Label.LabelStyle(titleFont, Color.WHITE);
        this.body = new Label.LabelStyle(bodyFont, Color.WHITE);
        this.muted = new Label.LabelStyle(bodyFont, TRAINING_TAG);
        this.button = buttonStyle(bodyFont);
    }

    /** A heading label. */
    public Label title(String text) {
        Label label = new Label(text, title);
        label.setFontScale(TITLE_SCALE);
        return label;
    }

    /** A normal text label. */
    public Label body(String text) {
        return new Label(text, body);
    }

    /** A quieter label, used for the training agent tag. */
    public Label muted(String text) {
        return new Label(text, muted);
    }

    /** A filled text button. */
    public TextButton button(String text) {
        return new TextButton(text, button);
    }

    /** The plain fill used for panels behind HUD text. */
    public Drawable panel(Color color) {
        return new TextureRegionDrawable(pixel).tint(color);
    }

    /** The look of the spy mission overlay: a dark panel over a dimmed match. */
    public OverlayLook overlayLook() {
        return new OverlayLook(body, button, panel(OVERLAY_PANEL), panel(OVERLAY_DIM));
    }

    private TextButton.TextButtonStyle buttonStyle(BitmapFont font) {
        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
        style.font = font;
        style.fontColor = Color.WHITE;
        style.disabledFontColor = Color.LIGHT_GRAY;
        style.up = panel(BUTTON);
        style.over = panel(BUTTON_OVER);
        style.down = panel(BUTTON_DOWN);
        style.disabled = panel(BUTTON_DISABLED);
        return style;
    }

    private static Texture whitePixel() {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return texture;
    }

    @Override
    public void dispose() {
        pixel.dispose();
    }
}
