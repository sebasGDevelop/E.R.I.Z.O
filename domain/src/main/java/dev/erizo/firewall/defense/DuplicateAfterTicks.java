package dev.erizo.firewall.defense;

import java.util.Collections;
import java.util.List;

/** Copies an enemy that came from a wave once it has stayed on the field for the given ticks. */
public record DuplicateAfterTicks(int ticks, int maxCopies) implements SpawnTrigger {

    public DuplicateAfterTicks {
        if (ticks <= 0) {
            throw new IllegalArgumentException("Duplication age must be positive");
        }
        if (maxCopies <= 0) {
            throw new IllegalArgumentException("Copies must be positive");
        }
    }

    @Override
    public boolean holdsFor(Enemy enemy, EnemyPath path) {
        return enemy.isOriginal() && enemy.ageTicks() == ticks;
    }

    @Override
    public List<EnemyKind> releasedFrom(Enemy source) {
        return Collections.nCopies(maxCopies, source.kind());
    }

    @Override
    public boolean removesSource() {
        return false;
    }
}
