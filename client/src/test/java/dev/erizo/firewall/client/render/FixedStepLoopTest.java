package dev.erizo.firewall.client.render;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;

class FixedStepLoopTest {

    private final FixedStepLoop loop = new FixedStepLoop();
    private int steps;

    private void countStep() {
        steps++;
    }

    @Test
    void advance_withLessThanOneTick_runsNoStep() {
        loop.advance(0.05, this::countStep);

        assertThat(steps).isZero();
    }

    @Test
    void advance_withExactlyOneTick_runsOneStep() {
        loop.advance(0.1, this::countStep);

        assertThat(steps).isEqualTo(1);
    }

    @Test
    void advance_withThreeTicksWorth_runsThreeSteps() {
        loop.advance(0.3, this::countStep);

        assertThat(steps).isEqualTo(3);
    }

    @Test
    void advance_carriesLeftoverTimeIntoAlpha() {
        loop.advance(0.15, this::countStep);

        assertThat(loop.alpha()).isCloseTo(0.5, within(1e-9));
    }

    @Test
    void advance_accumulatesLeftoverAcrossFrames() {
        loop.advance(0.06, this::countStep);
        loop.advance(0.06, this::countStep);

        assertThat(steps).isEqualTo(1);
    }

    @Test
    void advance_withHugeFrame_clampsToAvoidSpiralOfDeath() {
        loop.advance(5.0, this::countStep);

        assertThat(steps).isLessThanOrEqualTo(3);
    }

    @Test
    void advance_withNegativeFrame_runsNoStep() {
        loop.advance(-1.0, this::countStep);

        assertThat(steps).isZero();
    }

    @Test
    void alpha_atStart_isZero() {
        assertThat(loop.alpha()).isZero();
    }
}
