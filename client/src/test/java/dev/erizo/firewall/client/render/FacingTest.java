package dev.erizo.firewall.client.render;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.offset;

import org.junit.jupiter.api.Test;

class FacingTest {

    @Test
    void yawDegrees_movingAlongPositiveZ_facesZero() {
        float yaw = Facing.yawDegrees(new WorldPoint(0f, 0f, 0f), new WorldPoint(0f, 0f, 1f));

        assertThat(yaw).isCloseTo(0f, offset(1e-4f));
    }

    @Test
    void yawDegrees_movingAlongPositiveX_facesNinety() {
        float yaw = Facing.yawDegrees(new WorldPoint(0f, 0f, 0f), new WorldPoint(1f, 0f, 0f));

        assertThat(yaw).isCloseTo(90f, offset(1e-4f));
    }

    @Test
    void yawDegrees_withNoMovement_isZero() {
        float yaw = Facing.yawDegrees(new WorldPoint(2f, 0f, 2f), new WorldPoint(2f, 0f, 2f));

        assertThat(yaw).isZero();
    }
}
