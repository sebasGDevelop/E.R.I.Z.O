package dev.erizo.firewall.client.assets;

/** The primitive shape drawn for a missing model id. */
public enum PlaceholderShape {
    CYLINDER,
    SPHERE,
    BOX;

    /** The placeholder shape for a model id: cylinder for towers, sphere for enemies, box otherwise. */
    public static PlaceholderShape forModelId(String id) {
        if (id.startsWith("tower.")) {
            return CYLINDER;
        }
        if (id.startsWith("enemy.")) {
            return SPHERE;
        }
        return BOX;
    }
}
