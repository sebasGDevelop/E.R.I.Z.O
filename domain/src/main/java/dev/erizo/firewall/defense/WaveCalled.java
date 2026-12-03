package dev.erizo.firewall.defense;

/** Published when the player calls a wave early, with the called wave and the bonus bits it paid. */
public record WaveCalled(int waveNumber, int bonusBits) implements DomainEvent {

    @Override
    public void dispatchTo(DomainEventListener listener) {
        listener.onWaveCalled(this);
    }
}
