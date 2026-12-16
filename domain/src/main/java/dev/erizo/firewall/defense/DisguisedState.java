package dev.erizo.firewall.defense;

/** A disguised enemy moves normally but cannot be targeted; once spotted it turns normal after the tick. */
public final class DisguisedState implements EnemyState {

    private final boolean spotted;

    public DisguisedState() {
        this(false);
    }

    private DisguisedState(boolean spotted) {
        this.spotted = spotted;
    }

    @Override
    public double speedMultiplier() {
        return 1.0;
    }

    @Override
    public boolean canBeTargeted() {
        return false;
    }

    @Override
    public boolean isMoving() {
        return true;
    }

    @Override
    public boolean isDisinfected() {
        return false;
    }

    @Override
    public EnemyState afterTick() {
        return spotted ? new NormalState() : this;
    }

    @Override
    public EnemyState spotted() {
        return new DisguisedState(true);
    }
}
