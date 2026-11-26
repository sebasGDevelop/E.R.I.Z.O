package dev.erizo.firewall.client.render;

/**
 * The isometric camera's rotation and zoom, as four 90-degree yaw steps and a clamped zoom.
 */
public final class IsoCameraState {

    private static final int YAW_STEPS = 4;
    private static final float DEGREES_PER_STEP = 90f;
    private static final float BASE_YAW_DEGREES = 45f;
    static final float MIN_ZOOM = 0.5f;
    static final float MAX_ZOOM = 2.0f;

    private int yawStep;
    private float zoom;

    public IsoCameraState() {
        this.yawStep = 0;
        this.zoom = 1.0f;
    }

    /** Rotates one step clockwise, wrapping after a full turn. */
    public void rotateClockwise() {
        yawStep = Math.floorMod(yawStep + 1, YAW_STEPS);
    }

    /** Rotates one step counterclockwise, wrapping after a full turn. */
    public void rotateCounterclockwise() {
        yawStep = Math.floorMod(yawStep - 1, YAW_STEPS);
    }

    /** Adds the given amount to the zoom, clamped to its limits. */
    public void zoomBy(float amount) {
        zoom = Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, zoom + amount));
    }

    /** The camera yaw in degrees for the current step, offset from the isometric base angle. */
    public float yawDegrees() {
        return BASE_YAW_DEGREES + yawStep * DEGREES_PER_STEP;
    }

    public int yawStep() {
        return yawStep;
    }

    public float zoom() {
        return zoom;
    }
}
