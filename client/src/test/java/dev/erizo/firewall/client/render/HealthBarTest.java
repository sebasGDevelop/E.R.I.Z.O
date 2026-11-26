package dev.erizo.firewall.client.render;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.offset;

import org.junit.jupiter.api.Test;

class HealthBarTest {

    private static final WorldPoint ORIGIN = new WorldPoint(0f, 0f, 0f);

    @Test
    void isVisible_atFullHealth_isFalse() {
        assertThat(new HealthBar(ORIGIN, 10, 10).isVisible()).isFalse();
    }

    @Test
    void isVisible_whenDamaged_isTrue() {
        assertThat(new HealthBar(ORIGIN, 4, 10).isVisible()).isTrue();
    }

    @Test
    void isVisible_whenDisinfected_isFalse() {
        assertThat(new HealthBar(ORIGIN, 0, 10).isVisible()).isFalse();
    }

    @Test
    void fill_isTheShareOfHealthLeft() {
        assertThat(new HealthBar(ORIGIN, 3, 6).fill()).isCloseTo(0.5f, offset(1e-6f));
    }

    @Test
    void fill_withNoMaximum_isZero() {
        assertThat(new HealthBar(ORIGIN, 3, 0).fill()).isZero();
    }
}
