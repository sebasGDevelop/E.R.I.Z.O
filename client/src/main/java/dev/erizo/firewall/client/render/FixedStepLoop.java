package dev.erizo.firewall.client.render;

/**
 * Advances the simulation in fixed ticks from variable frame times and exposes an interpolation alpha.
 */
public final class FixedStepLoop {

    private static final double TICKS_PER_SECOND = 10.0;
    private static final double SECONDS_PER_TICK = 1.0 / TICKS_PER_SECOND;
    private static final double STEP_EPSILON = 1e-9;
    private static final double MAX_ACCUMULATED_SECONDS = 0.35;

    private double accumulator;

    /** Adds a frame's elapsed seconds and runs one step per whole tick it completes. */
    public void advance(double frameSeconds, Runnable step) {
        accumulator += clamp(frameSeconds);
        while (accumulator >= SECONDS_PER_TICK - STEP_EPSILON) {
            step.run();
            accumulator -= SECONDS_PER_TICK;
        }
        if (accumulator < 0.0) {
            accumulator = 0.0;
        }
    }

    /** How far the render is between the last tick and the next, from 0 at a tick to near 1 before the next. */
    public double alpha() {
        return accumulator / SECONDS_PER_TICK;
    }

    private double clamp(double frameSeconds) {
        if (frameSeconds < 0.0) {
            return 0.0;
        }
        return Math.min(frameSeconds, MAX_ACCUMULATED_SECONDS);
    }
}
