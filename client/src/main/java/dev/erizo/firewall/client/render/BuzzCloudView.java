package dev.erizo.firewall.client.render;

import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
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

    /** Positions the member at the given index between its previous and current tick points. */
    public void moveMember(int index, WorldPoint previous, WorldPoint current, double alpha) {
        WorldPoint point = previous.interpolateTo(current, alpha);
        members.get(index).transform.setToTranslation(point.x(), point.y(), point.z());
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
