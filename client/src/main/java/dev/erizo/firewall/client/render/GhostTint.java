package dev.erizo.firewall.client.render;

import com.badlogic.gdx.graphics.Color;

/** The tint a placement ghost shows: green when placement is valid, red when it is not. */
public enum GhostTint {
    VALID(Color.LIME),
    INVALID(Color.RED);

    private final Color color;

    GhostTint(Color color) {
        this.color = color;
    }

    /** The tint for the given placement validity. */
    public static GhostTint forValidity(boolean canPlace) {
        return canPlace ? VALID : INVALID;
    }

    public Color color() {
        return color;
    }
}
