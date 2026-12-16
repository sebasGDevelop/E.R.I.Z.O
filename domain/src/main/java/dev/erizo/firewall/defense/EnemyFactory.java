package dev.erizo.firewall.defense;

import dev.erizo.firewall.shared.EnemyId;

/** Creates enemies from content type ids, assigning each a match-unique id. */
public final class EnemyFactory {

    private long nextId;

    public EnemyFactory() {
        this.nextId = 1;
    }

    /** Creates an enemy for the given content type id in the first wave, rejecting an unknown type. */
    public Enemy create(String enemyType) {
        return create(enemyType, 1);
    }

    /** Creates an enemy for the given content type id belonging to the given wave. */
    public Enemy create(String enemyType, int waveNumber) {
        EnemyKind kind = EnemyKind.fromContentId(enemyType);
        return Enemy.spawn(new EnemyId(nextId++), kind, waveNumber);
    }

    /** Creates an enemy of the given kind released by the source, where it stands and in its wave. */
    public Enemy releaseFrom(Enemy source, EnemyKind kind) {
        return Enemy.releasedBy(new EnemyId(nextId++), kind, source);
    }
}
