package dev.erizo.firewall.defense;

import java.util.Collections;
import java.util.List;

/** Opens an enemy once it passes the given fraction of the path, replacing it with its cargo. */
public record OpenAtPathFraction(double fraction, EnemyKind spawnType, int count) implements SpawnTrigger {

    public OpenAtPathFraction {
        if (fraction <= 0 || fraction >= 1) {
            throw new IllegalArgumentException("Path fraction must be between 0 and 1");
        }
        if (count <= 0) {
            throw new IllegalArgumentException("Cargo count must be positive");
        }
    }

    @Override
    public boolean holdsFor(Enemy enemy, EnemyPath path) {
        return enemy.pathProgress(path) > fraction;
    }

    @Override
    public List<EnemyKind> releasedFrom(Enemy source) {
        return Collections.nCopies(count, spawnType);
    }

    @Override
    public boolean removesSource() {
        return true;
    }
}
