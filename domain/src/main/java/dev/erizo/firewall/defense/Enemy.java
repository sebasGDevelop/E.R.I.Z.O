package dev.erizo.firewall.defense;

import dev.erizo.firewall.shared.EnemyId;
import dev.erizo.firewall.shared.GridPosition;

/** A single malware unit walking the path, with health and a behavioural state. */
public final class Enemy {

    private final EnemyId id;
    private final EnemyKind kind;
    private final int waveNumber;
    private final boolean original;
    private int health;
    private int ageTicks;
    private double progress;
    private EnemyState state;
    private boolean resolved;

    private Enemy(EnemyId id, EnemyKind kind, int waveNumber, boolean original, double progress) {
        this.id = id;
        this.kind = kind;
        this.waveNumber = waveNumber;
        this.original = original;
        this.health = kind.stats().health();
        this.ageTicks = 0;
        this.progress = progress;
        this.state = kind.startsDisguised() ? new DisguisedState() : new NormalState();
        this.resolved = false;
    }

    /** Creates an enemy of the given kind for the given wave, at the path start with full health. */
    public static Enemy spawn(EnemyId id, EnemyKind kind, int waveNumber) {
        return new Enemy(id, kind, waveNumber, true, 0.0);
    }

    /** Creates an enemy of the given kind belonging to the first wave, for tests and setup. */
    public static Enemy spawn(EnemyId id, EnemyKind kind) {
        return spawn(id, kind, 1);
    }

    /** Creates an enemy released by another one, in its wave and at its distance along the path. */
    public static Enemy releasedBy(EnemyId id, EnemyKind kind, Enemy source) {
        return new Enemy(id, kind, source.waveNumber, false, source.progress);
    }

    /** Advances one tick: moves along the path if still moving, then ages the state. */
    public void advance() {
        if (state.isMoving()) {
            progress += kind.stats().speedTilesPerTick() * state.speedMultiplier();
        }
        state = state.afterTick();
        ageTicks++;
    }

    /** Applies damage and disinfects the enemy when its health is spent. */
    public void takeDamage(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Damage cannot be negative");
        }
        health = Math.max(0, health - amount);
        if (health == 0) {
            state = new DisinfectedState();
        }
    }

    /** Reveals a disguised enemy so towers can target it. */
    public void reveal() {
        if (!state.canBeTargeted() && !state.isDisinfected()) {
            state = new NormalState();
        }
    }

    /** Marks a disguised enemy as spotted so it turns targetable from the next tick on. */
    public void spot() {
        state = state.spotted();
    }

    /** Slows the enemy for a number of ticks unless it has left play. */
    public void slow(double multiplier, int ticks) {
        if (!state.isDisinfected()) {
            state = new SlowedState(multiplier, ticks);
        }
    }

    public GridPosition positionOn(EnemyPath path) {
        return path.positionAt(progress);
    }

    /** How far along the path the enemy is, from 0.0 at the spawn to 1.0 at the node. */
    public double pathProgress(EnemyPath path) {
        return Math.min(1.0, progress / path.length());
    }

    public boolean hasReachedNode(EnemyPath path) {
        return path.reachesNode(progress);
    }

    public boolean canBeTargeted() {
        return state.canBeTargeted();
    }

    public boolean isDisinfected() {
        return state.isDisinfected();
    }

    /** Marks the enemy as removed from play after it is disinfected or leaks. */
    public void markResolved() {
        resolved = true;
    }

    /** Whether the enemy has left play, by disinfection or by reaching the node. */
    public boolean isResolved() {
        return resolved;
    }

    public boolean isSwarmMember() {
        return kind.swarmMember();
    }

    public EnemyId id() {
        return id;
    }

    public EnemyKind kind() {
        return kind;
    }

    public int waveNumber() {
        return waveNumber;
    }

    /** Whether the enemy came from a wave rather than being released by another enemy. */
    public boolean isOriginal() {
        return original;
    }

    /** The ticks this enemy has been on the field. */
    public int ageTicks() {
        return ageTicks;
    }

    public int health() {
        return health;
    }

    public double progress() {
        return progress;
    }

    public int leak() {
        return kind.stats().nodeDamage();
    }

    public int bounty() {
        return kind.stats().bitsReward();
    }
}
