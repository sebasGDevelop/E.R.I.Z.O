package dev.erizo.firewall.community;

/** The wave modifier of a daily challenge and the factor it applies to the score. */
public enum WaveModifier {
    CALM_FURROW("Calm furrow", 1.0),
    SWARM_SEASON("Swarm season", 1.25),
    NIGHT_SHIFT("Night shift", 1.5);

    private final String title;
    private final double scoreMultiplier;

    WaveModifier(String title, double scoreMultiplier) {
        this.title = title;
        this.scoreMultiplier = scoreMultiplier;
    }

    public String title() {
        return title;
    }

    public double scoreMultiplier() {
        return scoreMultiplier;
    }
}
