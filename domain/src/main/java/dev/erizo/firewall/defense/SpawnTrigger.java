package dev.erizo.firewall.defense;

import java.util.List;

/** A rule that releases other enemies from an enemy once its condition holds. */
public interface SpawnTrigger {

    /** Whether the condition holds for the enemy where it now stands on the path. */
    boolean holdsFor(Enemy enemy, EnemyPath path);

    /** The kinds of the enemies released from the source when the condition holds. */
    List<EnemyKind> releasedFrom(Enemy source);

    /** Whether the source leaves the field, with no bounty and no leak, when it releases. */
    boolean removesSource();
}
