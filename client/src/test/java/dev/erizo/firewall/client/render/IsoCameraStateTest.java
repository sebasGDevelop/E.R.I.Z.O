package dev.erizo.firewall.client.render;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.offset;

import org.junit.jupiter.api.Test;

class IsoCameraStateTest {

    private final IsoCameraState state = new IsoCameraState();

    @Test
    void new_startsAtFirstYawStep() {
        assertThat(state.yawStep()).isZero();
    }

    @Test
    void rotateClockwise_advancesOneStep() {
        state.rotateClockwise();

        assertThat(state.yawStep()).isEqualTo(1);
    }

    @Test
    void rotateClockwise_fourTimes_returnsToStart() {
        state.rotateClockwise();
        state.rotateClockwise();
        state.rotateClockwise();
        state.rotateClockwise();

        assertThat(state.yawStep()).isZero();
    }

    @Test
    void rotateCounterclockwise_fromStart_wrapsToLastStep() {
        state.rotateCounterclockwise();

        assertThat(state.yawStep()).isEqualTo(3);
    }

    @Test
    void yawDegrees_atSecondStep_isBasePlusNinety() {
        state.rotateClockwise();

        assertThat(state.yawDegrees()).isCloseTo(135f, offset(1e-4f));
    }

    @Test
    void zoomBy_withinLimits_changesZoom() {
        state.zoomBy(0.5f);

        assertThat(state.zoom()).isCloseTo(1.5f, offset(1e-5f));
    }

    @Test
    void zoomBy_belowMinimum_clampsToMinimum() {
        state.zoomBy(-5f);

        assertThat(state.zoom()).isEqualTo(IsoCameraState.MIN_ZOOM);
    }

    @Test
    void zoomBy_aboveMaximum_clampsToMaximum() {
        state.zoomBy(5f);

        assertThat(state.zoom()).isEqualTo(IsoCameraState.MAX_ZOOM);
    }
}
