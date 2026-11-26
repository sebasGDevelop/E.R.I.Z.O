package dev.erizo.firewall.client.render;

/** The direction a moving model faces, as a yaw angle around the vertical axis. */
public final class Facing {

    private Facing() {
    }

    /** The yaw in degrees for movement from one point to another, 0 when there is no movement. */
    public static float yawDegrees(WorldPoint from, WorldPoint to) {
        float dx = to.x() - from.x();
        float dz = to.z() - from.z();
        if (dx == 0f && dz == 0f) {
            return 0f;
        }
        return (float) Math.toDegrees(Math.atan2(dx, dz));
    }
}
