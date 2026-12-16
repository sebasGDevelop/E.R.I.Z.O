package dev.erizo.firewall.client.defense;

import dev.erizo.firewall.client.render.Facing;
import dev.erizo.firewall.client.render.WorldPoint;
import dev.erizo.firewall.defense.Enemy;
import dev.erizo.firewall.defense.EnemyPath;
import dev.erizo.firewall.shared.EnemyId;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Each active enemy's position at the previous and current tick, for smooth drawing between ticks. */
public final class EnemyTracks {

    private final EnemyPath path;
    private final Map<EnemyId, Float> lastYaw = new HashMap<>();
    private Map<EnemyId, WorldPoint> previous = Map.of();
    private Map<EnemyId, WorldPoint> current = Map.of();
    private List<Enemy> active = List.of();

    public EnemyTracks(EnemyPath path) {
        this.path = path;
    }

    /** Records where the active enemies stand after a tick, keeping the tick before for interpolation. */
    public void capture(List<Enemy> activeEnemies) {
        previous = current;
        Map<EnemyId, WorldPoint> next = new LinkedHashMap<>();
        for (Enemy enemy : activeEnemies) {
            next.put(enemy.id(), PathPoint.at(path, enemy.progress()));
        }
        current = next;
        active = List.copyOf(activeEnemies);
        lastYaw.keySet().retainAll(current.keySet());
    }

    /** Where to draw the enemy a fraction alpha of the way from its previous to its current position. */
    public WorldPoint pointAt(EnemyId id, double alpha) {
        WorldPoint to = current.get(id);
        return previous.getOrDefault(id, to).interpolateTo(to, alpha);
    }

    /** The direction the enemy faces, kept from its last move while it stands still. */
    public float yawDegrees(EnemyId id) {
        WorldPoint to = current.get(id);
        WorldPoint from = previous.getOrDefault(id, to);
        if (!from.equals(to)) {
            lastYaw.put(id, Facing.yawDegrees(from, to));
        }
        return lastYaw.getOrDefault(id, 0f);
    }

    /** The enemy's position at the latest tick, empty once it has left play. */
    public Optional<WorldPoint> lastKnown(EnemyId id) {
        return Optional.ofNullable(current.get(id));
    }

    public WorldPoint pathPoint(double distance) {
        return PathPoint.at(path, distance);
    }

    /** The enemies in play at the latest tick. */
    public List<Enemy> active() {
        return active;
    }
}
