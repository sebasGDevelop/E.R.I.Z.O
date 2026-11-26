package dev.erizo.firewall.client.assets;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.g3d.Material;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;

/**
 * Builds the colored primitive models used when a model id is missing.
 */
public final class PlaceholderFactory {

    private static final long ATTRIBUTES =
            VertexAttributes.Usage.Position | VertexAttributes.Usage.Normal;

    private final ModelBuilder modelBuilder = new ModelBuilder();

    /** A primitive model whose shape matches the model id's category. */
    public Model modelFor(String id) {
        return switch (PlaceholderShape.forModelId(id)) {
            case CYLINDER -> cylinder();
            case SPHERE -> sphere();
            case BOX -> box();
        };
    }

    private Model cylinder() {
        return modelBuilder.createCylinder(0.8f, 1.2f, 0.8f, 12, material(Color.GRAY), ATTRIBUTES);
    }

    private Model sphere() {
        return modelBuilder.createSphere(0.6f, 0.6f, 0.6f, 12, 12, material(Color.SALMON), ATTRIBUTES);
    }

    private Model box() {
        return modelBuilder.createBox(1f, 0.1f, 1f, material(Color.LIGHT_GRAY), ATTRIBUTES);
    }

    private Material material(Color color) {
        return new Material(ColorAttribute.createDiffuse(color));
    }
}
