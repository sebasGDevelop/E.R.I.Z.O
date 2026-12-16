package dev.erizo.firewall.community;

import dev.erizo.firewall.defense.CallWaveCommand;
import dev.erizo.firewall.defense.ChangeTargetCommand;
import dev.erizo.firewall.defense.MatchCommand;
import dev.erizo.firewall.defense.PlaceTowerCommand;
import dev.erizo.firewall.defense.SellTowerCommand;
import dev.erizo.firewall.defense.UpgradeTowerCommand;

/** The kinds of player command a match records, each with the details it needs and the command it replays as. */
public enum CommandType {
    PLACE_TOWER(true, true, false, false) {
        @Override
        MatchCommand replayed(RecordedCommand command) {
            return new PlaceTowerCommand(command.tick(), command.tower(), command.position());
        }
    },
    UPGRADE_TOWER(true, false, true, false) {
        @Override
        MatchCommand replayed(RecordedCommand command) {
            return new UpgradeTowerCommand(command.tick(), command.position(), command.upgrade());
        }
    },
    SELL_TOWER(true, false, false, false) {
        @Override
        MatchCommand replayed(RecordedCommand command) {
            return new SellTowerCommand(command.tick(), command.position());
        }
    },
    CHANGE_TARGET(true, false, false, true) {
        @Override
        MatchCommand replayed(RecordedCommand command) {
            return new ChangeTargetCommand(command.tick(), command.position(), command.strategy());
        }
    },
    CALL_WAVE(false, false, false, false) {
        @Override
        MatchCommand replayed(RecordedCommand command) {
            return new CallWaveCommand(command.tick());
        }
    };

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

    abstract MatchCommand replayed(RecordedCommand command);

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
