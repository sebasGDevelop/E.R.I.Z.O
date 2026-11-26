package dev.erizo.firewall.client.render;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.offset;

import dev.erizo.firewall.shared.GridPosition;
import org.junit.jupiter.api.Test;

class WorldPointTest {

    @Test
    void ofGrid_mapsGridYToWorldZ() {
        WorldPoint point = WorldPoint.ofGrid(new GridPosition(3, 5));

        assertThat(point).isEqualTo(new WorldPoint(3f, 0f, 5f));
    }

    @Test
    void interpolateTo_atHalf_isMidpoint() {
        WorldPoint start = new WorldPoint(0f, 0f, 0f);

        WorldPoint mid = start.interpolateTo(new WorldPoint(4f, 0f, 2f), 0.5);

        assertThat(mid).isEqualTo(new WorldPoint(2f, 0f, 1f));
    }

    @Test
    void interpolateTo_atZero_staysAtStart() {
        WorldPoint start = new WorldPoint(1f, 0f, 1f);

        WorldPoint result = start.interpolateTo(new WorldPoint(9f, 0f, 9f), 0.0);

        assertThat(result).isEqualTo(start);
    }

    @Test
    void interpolateTo_aboveOne_clampsToTarget() {
        WorldPoint start = new WorldPoint(0f, 0f, 0f);
        WorldPoint target = new WorldPoint(4f, 0f, 4f);

        WorldPoint result = start.interpolateTo(target, 1.5);

        assertThat(result).isEqualTo(target);
    }

    @Test
    void interpolateTo_partWay_movesProportionally() {
        WorldPoint start = new WorldPoint(0f, 0f, 0f);

        WorldPoint result = start.interpolateTo(new WorldPoint(10f, 0f, 0f), 0.3);

        assertThat(result.x()).isCloseTo(3f, offset(1e-5f));
    }
}
