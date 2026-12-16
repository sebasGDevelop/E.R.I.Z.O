package dev.erizo.firewall.client.render;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector3;

/**
 * A fixed isometric orthographic camera looking at the map center, with four yaw steps and zoom.
 */
public final class IsoCamera {

    private static final float PITCH_DEGREES = 35f;
    private static final float DISTANCE = 40f;
    private static final float VIEWPORT_TILES = 10.6f;

    private final OrthographicCamera camera;
    private final IsoCameraState state = new IsoCameraState();
    private final Vector3 target;

    public IsoCamera(float viewportWidth, float viewportHeight, WorldPoint mapCenter) {
        this.target = new Vector3(mapCenter.x(), mapCenter.y() + 0.5f, mapCenter.z());
        float aspect = viewportWidth / viewportHeight;
        float height = Math.max(VIEWPORT_TILES, 15.3f / aspect);
        this.camera = new OrthographicCamera(height * aspect, height);
        this.camera.near = 0.1f;
        this.camera.far = 100f;
        reposition();
    }

    /** Rotates the view 90 degrees clockwise, as the player presses E. */
    public void rotateClockwise() {
        state.rotateClockwise();
        reposition();
    }

    /** Rotates the view 90 degrees counterclockwise, as the player presses Q. */
    public void rotateCounterclockwise() {
        state.rotateCounterclockwise();
        reposition();
    }

    /** Zooms by the given amount within limits, as the player scrolls the wheel. */
    public void zoomBy(float amount) {
        state.zoomBy(amount);
        camera.zoom = state.zoom();
        camera.update();
    }

    /** Keeps the view the same number of tiles tall when the window changes size. */
    public void resize(float viewportWidth, float viewportHeight) {
        if (viewportWidth <= 0 || viewportHeight <= 0) {
            return;
        }
        float aspect = viewportWidth / viewportHeight;
        camera.viewportHeight = Math.max(VIEWPORT_TILES, 15.3f / aspect);
        camera.viewportWidth = camera.viewportHeight * aspect;
        camera.update();
    }

    /** The underlying camera to hand to a model batch. */
    public OrthographicCamera camera() {
        return camera;
    }

    private void reposition() {
        double yaw = Math.toRadians(state.yawDegrees());
        double pitch = Math.toRadians(PITCH_DEGREES);
        float horizontal = (float) (DISTANCE * Math.cos(pitch));
        float height = (float) (DISTANCE * Math.sin(pitch));
        camera.position.set(
                target.x + horizontal * (float) Math.cos(yaw),
                target.y + height,
                target.z + horizontal * (float) Math.sin(yaw));
        camera.up.set(0f, 1f, 0f);
        camera.lookAt(target);
        camera.zoom = state.zoom();
        camera.update();
    }
}
