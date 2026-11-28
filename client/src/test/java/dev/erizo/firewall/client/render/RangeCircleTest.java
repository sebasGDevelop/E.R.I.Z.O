package dev.erizo.firewall.client.render;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class RangeCircleTest {

    private static final WorldPoint CENTER = new WorldPoint(4f, 0f, 3f);

    private static double distanceFromCenter(WorldPoint point) {
        double dx = point.x() - CENTER.x();
        double dz = point.z() - CENTER.z();
        return Math.sqrt(dx * dx + dz * dz);
    }

    @Test
    void outline_hasOnePointPerSegment() {
        assertThat(RangeCircle.outline(CENTER, 2.0, 48)).hasSize(48);
    }

    @Test
    void outline_pointsLieOnTheRadius() {
        List<WorldPoint> points = RangeCircle.outline(CENTER, 2.5, 16);

        assertThat(points).allSatisfy(point ->
                assertThat(distanceFromCenter(point)).isBetween(2.5 - 1e-5, 2.5 + 1e-5));
    }

    @Test
    void outline_staysOnTheGroundPlane() {
        assertThat(RangeCircle.outline(CENTER, 2.0, 16)).allMatch(point -> point.y() == CENTER.y());
    }
}
