package dev.erizo.firewall.client.render;

/** A short-lived number that rises and fades above a point, such as a disinfection bounty. */
public final class FloatingNumber {

    static final float LIFETIME_SECONDS = 1.0f;
    static final float RISE_UNITS = 0.8f;

    private final String text;
    private final WorldPoint origin;
    private float ageSeconds;

    public FloatingNumber(String text, WorldPoint origin) {
        this.text = text;
        this.origin = origin;
    }

    /** The floating number for a bounty of the given bits. */
    public static FloatingNumber bounty(int bits, WorldPoint at) {
        return new FloatingNumber("+" + bits, at);
    }

    /** Ages the number by the given frame time; negative times are ignored. */
    public void update(float deltaSeconds) {
        ageSeconds = Math.min(LIFETIME_SECONDS, ageSeconds + Math.max(0f, deltaSeconds));
    }

    /** Where the number is drawn now, risen above its origin as it ages. */
    public WorldPoint position() {
        return new WorldPoint(origin.x(), origin.y() + RISE_UNITS * progress(), origin.z());
    }

    /** The opacity, fading from 1 to 0 over its lifetime. */
    public float opacity() {
        return 1f - progress();
    }

    public boolean isExpired() {
        return ageSeconds >= LIFETIME_SECONDS;
    }

    public String text() {
        return text;
    }

    private float progress() {
        return ageSeconds / LIFETIME_SECONDS;
    }
}
