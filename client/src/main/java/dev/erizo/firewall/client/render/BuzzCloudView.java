package dev.erizo.firewall.client.render;

import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import dev.erizo.firewall.client.assets.AssetCatalog;
import dev.erizo.firewall.defense.EnemyKind;
import java.util.ArrayList;
import java.util.List;

/** Draws the Buzz Cloud swarm from one shared model, so many members keep the frame rate. */
public final class BuzzCloudView {

    private final Model sharedModel;
    private final List<ModelInstance> members = new ArrayList<>();

    public BuzzCloudView(AssetCatalog catalog) {
        this.sharedModel = catalog.model(UnitModelIds.enemyModel(EnemyKind.BUZZ_CLOUD_MEMBER));
    }

    /** Resizes the swarm to the given number of members, reusing the one shared model. */
    public void resize(int memberCount) {
        while (members.size() < memberCount) {
            members.add(new ModelInstance(sharedModel));
        }
        while (members.size() > memberCount) {
            members.remove(members.size() - 1);
        }
    }

    /** Places the member at the given index on a world point. */
    public void placeMember(int index, WorldPoint at) {
        members.get(index).transform.setToTranslation(at.x(), at.y(), at.z());
    }

    void fly(int index, WorldPoint at, float yaw, float phase) {
        float sway = MathUtils.sin(phase);
        members.get(index).transform.setToTranslation(at.x() + sway * 0.15f,
                        at.y() + 0.23f + 0.09f * MathUtils.sin(phase * 2f),
                        at.z() + MathUtils.cos(phase) * 0.15f)
                .rotate(Vector3.Y, yaw).rotate(Vector3.Z, -14f * sway);
    }

    /** Draws every swarm member with the given batch and lighting. */
    public void render(ModelBatch batch, Environment environment) {
        for (ModelInstance member : members) {
            batch.render(member, environment);
        }
    }

    public int memberCount() {
        return members.size();
    }
}
