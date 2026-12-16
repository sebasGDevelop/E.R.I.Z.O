package dev.erizo.firewall.client.screen;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.utils.Disposable;
import dev.erizo.firewall.client.assets.AssetCatalog;

/** Shared colors, type and stretchable rounded surfaces. */
public final class UiStyles implements Disposable {

    public static final Color DARK = Color.valueOf("153e3cf5");
    private static final Color CREAM = Color.valueOf("fff5d8");

    private final AssetCatalog catalog;
    private final GameOptions options;
    private final Texture surface = roundedSurface();
    private final Texture lock = symbol(true);
    private final Texture pointer = symbol(false);
    private final Label.LabelStyle title;
    private final Label.LabelStyle body;
    private final Label.LabelStyle accent;
    private final Label.LabelStyle muted;
    private final TextButton.TextButtonStyle button;
    private final TextButton.TextButtonStyle primary;

    public UiStyles(AssetCatalog catalog) {
        this.catalog = catalog;
        this.options = new GameOptions(catalog);
        BitmapFont titleFont = catalog.font("font.title");
        BitmapFont bodyFont = catalog.font("font.body");
        BitmapFont accentFont = catalog.font("font.accent");
        accent = new Label.LabelStyle(accentFont, CREAM);
        title = new Label.LabelStyle(titleFont, CREAM);
        body = new Label.LabelStyle(bodyFont, CREAM);
        muted = new Label.LabelStyle(bodyFont, Color.valueOf("c0e4cd"));
        button = buttonStyle(accentFont, "22605a", "30836b", "17463f", CREAM);
        primary = buttonStyle(accentFont, "ffbd36", "ffdb55", "e89024", Color.valueOf("45263a"));
    }

    public GameOptions options() {
        return options;
    }

    public Image image(String id) {
        return new Image(catalog.icon(id));
    }

    public Label title(String text) {
        Label label = new Label(text, title);
        label.setFontScale(0.68f);
        return label;
    }

    public Label body(String text) {
        return new Label(text, body);
    }

    public Label accent(String text) {
        return new Label(text, accent);
    }

    public Label muted(String text) {
        return new Label(text, muted);
    }

    public TextButton button(String text) {
        return clickable(new TextButton(text, button));
    }

    public TextButton primary(String text) {
        return clickable(new TextButton(text, primary));
    }

    private TextButton clickable(TextButton button) {
        button.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (!button.isDisabled()) {
                    options.play("sfx.ui.click");
                }
            }
        });
        return button;
    }

    public Image lockIcon() {
        return new Image(lock);
    }

    public Image pointer() {
        return new Image(pointer);
    }

    private static Texture symbol(boolean lock) {
        Pixmap p = new Pixmap(64, 64, Pixmap.Format.RGBA8888);
        p.setBlending(Pixmap.Blending.None);
        if (lock) {
            p.setColor(Color.valueOf("fff3cb"));
            p.fillCircle(32, 23, 18);
            p.setColor(Color.CLEAR);
            p.fillCircle(32, 23, 11);
            p.setColor(Color.valueOf("ffcc64"));
            p.fillRectangle(9, 24, 46, 34);
            p.setColor(Color.valueOf("453337"));
            p.fillCircle(32, 38, 6);
            p.fillRectangle(29, 40, 7, 10);
        } else {
            p.setColor(Color.valueOf("482339"));
            p.fillRectangle(17, 2, 30, 32);
            p.fillTriangle(0, 25, 63, 25, 32, 63);
            p.setColor(Color.valueOf("ffc645"));
            p.fillRectangle(22, 7, 20, 29);
            p.fillTriangle(11, 30, 52, 30, 32, 55);
            p.setColor(Color.valueOf("fff2ab"));
            p.fillRectangle(22, 7, 20, 6);
        }
        Texture texture = new Texture(p);
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        p.dispose();
        return texture;
    }

    public Drawable panel(Color color) {
        NinePatch patch = new NinePatch(surface, 15, 15, 15, 15);
        patch.setColor(color);
        return new NinePatchDrawable(patch);
    }

    private TextButton.TextButtonStyle buttonStyle(BitmapFont font, String up, String over, String down, Color text) {
        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
        style.font = font;
        style.fontColor = text;
        style.disabledFontColor = Color.valueOf("abbfbb");
        style.up = panel(Color.valueOf(up));
        style.over = panel(Color.valueOf(over));
        style.down = panel(Color.valueOf(down));
        style.disabled = panel(Color.valueOf("324f50"));
        style.pressedOffsetY = -2;
        return style;
    }

    private static Texture roundedSurface() {
        Pixmap pixmap = new Pixmap(36, 36, Pixmap.Format.RGBA8888);
        pixmap.setBlending(Pixmap.Blending.None);
        for (int y = 0; y < 36; y++) {
            for (int x = 0; x < 36; x++) {
                double dx = Math.max(0, Math.abs(x - 17.5) - 4);
                double dy = Math.max(0, Math.abs(y - 17.5) - 4);
                double radius = Math.hypot(dx, dy);
                float shade = radius > 12.5 || y >= 32 ? 0.65f : 1f;
                float alpha = (float) Math.clamp(14.0 - radius, 0.0, 1.0);
                pixmap.drawPixel(x, y, Color.rgba8888(shade, shade, shade, alpha));
            }
        }
        Texture texture = new Texture(pixmap);
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        pixmap.dispose();
        return texture;
    }

    @Override
    public void dispose() {
        surface.dispose();
        lock.dispose();
        pointer.dispose();
    }
}
