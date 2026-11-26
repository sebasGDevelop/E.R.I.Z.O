package dev.erizo.firewall.client.render;

/** The tint a placement ghost shows: green when placement is valid, red when it is not. */
public enum GhostTint {
    VALID,
    INVALID;

    /** The tint for the given placement validity. */
    public static GhostTint forValidity(boolean canPlace) {
        return canPlace ? VALID : INVALID;
    }
}
