package dev.erizo.firewall.community;

/** The kinds of player command a match records, each with the details it needs. */
public enum CommandType {
    PLACE_TOWER(true, true, false, false),
    UPGRADE_TOWER(true, false, true, false),
    SELL_TOWER(true, false, false, false),
    CHANGE_TARGET(true, false, false, true),
    CALL_WAVE(false, false, false, false);

    private final boolean needsPosition;
    private final boolean needsTower;
    private final boolean needsUpgrade;
    private final boolean needsStrategy;

    CommandType(boolean needsPosition, boolean needsTower, boolean needsUpgrade, boolean needsStrategy) {
        this.needsPosition = needsPosition;
        this.needsTower = needsTower;
        this.needsUpgrade = needsUpgrade;
        this.needsStrategy = needsStrategy;
    }

    public boolean needsPosition() {
        return needsPosition;
    }

    public boolean needsTower() {
        return needsTower;
    }

    public boolean needsUpgrade() {
        return needsUpgrade;
    }

    public boolean needsStrategy() {
        return needsStrategy;
    }
}
