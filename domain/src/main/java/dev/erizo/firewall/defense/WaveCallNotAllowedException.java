package dev.erizo.firewall.defense;

/** Thrown when a wave is called at a moment the rules do not allow. */
public final class WaveCallNotAllowedException extends RuntimeException {

    public WaveCallNotAllowedException(String message) {
        super(message);
    }
}
