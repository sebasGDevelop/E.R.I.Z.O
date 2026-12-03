package dev.erizo.firewall.defense;

/** Calls the next wave early at a tick, rejecting a call the rules do not allow. */
public record CallWaveCommand(int tick) implements MatchCommand {

    @Override
    public void applyTo(DefenseMatch match) {
        match.callWave(tick);
    }
}
