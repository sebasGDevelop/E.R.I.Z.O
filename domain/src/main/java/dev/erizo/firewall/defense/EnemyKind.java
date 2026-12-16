package dev.erizo.firewall.defense;

import java.util.Optional;

/** The four malware kinds, each with its content id, base stats and traits. */
public enum EnemyKind {

    WORMY("wormy", new EnemyStats(6, 0.10, 5, 1), false, false, new DuplicateAfterTicks(60, 1)),
    TROJY("trojy", new EnemyStats(10, 0.08, 10, 2), false, false, new OpenAtPathFraction(0.5, WORMY, 2)),
    PHISHER("phisher", new EnemyStats(8, 0.12, 12, 2), true, false, null),
    BUZZ_CLOUD_MEMBER("buzz_cloud", new EnemyStats(1, 0.15, 1, 1), false, true, null);

    private final String contentId;
    private final EnemyStats stats;
    private final boolean startsDisguised;
    private final boolean swarmMember;
    private final SpawnTrigger spawnTrigger;

    EnemyKind(
            String contentId,
            EnemyStats stats,
            boolean startsDisguised,
            boolean swarmMember,
            SpawnTrigger spawnTrigger) {
        this.contentId = contentId;
        this.stats = stats;
        this.startsDisguised = startsDisguised;
        this.swarmMember = swarmMember;
        this.spawnTrigger = spawnTrigger;
    }

    /** The enemy kind for a content id, rejecting one that is not known. */
    public static EnemyKind fromContentId(String contentId) {
        for (EnemyKind kind : values()) {
            if (kind.contentId.equals(contentId)) {
                return kind;
            }
        }
        throw new UnknownEnemyTypeException("Unknown enemy type: " + contentId);
    }

    public String contentId() {
        return contentId;
    }

    public EnemyStats stats() {
        return stats;
    }

    public boolean startsDisguised() {
        return startsDisguised;
    }

    public boolean swarmMember() {
        return swarmMember;
    }

    /** The rule that makes this kind release other enemies, if it has one. */
    public Optional<SpawnTrigger> spawnTrigger() {
        return Optional.ofNullable(spawnTrigger);
    }
}
