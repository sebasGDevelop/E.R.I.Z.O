package dev.erizo.firewall.client.assets;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.g3d.Material;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.utils.MeshPartBuilder;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.graphics.g3d.utils.shapebuilders.BoxShapeBuilder;
import com.badlogic.gdx.graphics.g3d.utils.shapebuilders.CylinderShapeBuilder;
import com.badlogic.gdx.graphics.g3d.utils.shapebuilders.SphereShapeBuilder;
import com.badlogic.gdx.math.Matrix4;
import net.mgsx.gltf.scene3d.attributes.PBRColorAttribute;
import net.mgsx.gltf.scene3d.attributes.PBRFloatAttribute;

/**
 * Builds the colored primitive models and plain icon used when an asset id is missing.
 */
public final class PlaceholderFactory {

    private static final long ATTRIBUTES =
            VertexAttributes.Usage.Position | VertexAttributes.Usage.Normal;
    private static final int ICON_SIZE = 128;
    private static final int ROUND_DIVISIONS = 16;
    private static final float ROUGHNESS = 0.8f;

    private final ModelBuilder modelBuilder = new ModelBuilder();

    /** A plain square icon texture shown in place of any missing icon. */
    public Texture iconTexture() {
        Pixmap pixmap = new Pixmap(ICON_SIZE, ICON_SIZE, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.MAGENTA);
        pixmap.fill();
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return texture;
    }

    /** A primitive model shaped, colored and sized for the model id, with its bottom on the ground. */
    public Model modelFor(String id) {
        PlaceholderLook look = PlaceholderLook.forModelId(id);
        modelBuilder.begin();
        MeshPartBuilder part = modelBuilder.part(id, GL20.GL_TRIANGLES, ATTRIBUTES, material(look.color()));
        switch (look.shape()) {
            case CYLINDER -> cylinder(part, look);
            case SPHERE -> sphere(part, look);
            case BOX -> BoxShapeBuilder.build(part, 0f, look.centerY(), 0f, look.width(), look.height(), look.width());
        }
        return modelBuilder.end();
    }

    private static void cylinder(MeshPartBuilder part, PlaceholderLook look) {
        part.setVertexTransform(new Matrix4().setToTranslation(0f, look.centerY(), 0f));
        CylinderShapeBuilder.build(part, look.width(), look.height(), look.width(), ROUND_DIVISIONS);
    }

    private static void sphere(MeshPartBuilder part, PlaceholderLook look) {
        part.setVertexTransform(new Matrix4().setToTranslation(0f, look.centerY(), 0f));
        SphereShapeBuilder.build(part, look.width(), look.height(), look.width(), ROUND_DIVISIONS, ROUND_DIVISIONS);
    }

    private static Material material(Color color) {
        return new Material(
                ColorAttribute.createDiffuse(color),
                PBRColorAttribute.createBaseColorFactor(color),
                PBRFloatAttribute.createMetallic(0f),
                PBRFloatAttribute.createRoughness(ROUGHNESS));
    }


}
