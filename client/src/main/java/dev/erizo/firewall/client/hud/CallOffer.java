package dev.erizo.firewall.client.hud;

/** The call-wave offer shown on the HUD: the wave a call would start and the bonus bits it would pay. */
public record CallOffer(int waveNumber, int bonusBits) {

    /** The button label, such as "Call wave 3 (+40)". */
    public String label() {
        return "Call wave " + waveNumber + " (+" + bonusBits + ")";
    }
}
