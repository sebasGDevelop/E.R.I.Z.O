package dev.erizo.firewall.client.assets;

import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g3d.Model;

/**
 * Resolves asset ids to loaded models, icons, sounds and fonts, with placeholders for missing ids.
 */
public interface AssetCatalog {

    /** The model for the id, or a placeholder primitive when it is missing. */
    Model model(String id);

    /** The model for the id in the given theme, falling back to the base id then a placeholder. */
    default Model model(String id, String theme) {
        return model(id);
    }

    /** The icon region for the id, or a placeholder when it is missing. */
    TextureRegion icon(String id);

    /** The sound for the id, or a silent placeholder when it is missing. */
    Sound sound(String id);

    /** The font for the id, or a default font when it is missing. */
    BitmapFont font(String id);
}
