package dev.erizo.firewall.client.render;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.offset;

import org.junit.jupiter.api.Test;

class FloatingNumberTest {

    private final FloatingNumber number = FloatingNumber.bounty(5, new WorldPoint(2f, 0f, 3f));

    @Test
    void bounty_showsBitsWithPlusSign() {
        assertThat(number.text()).isEqualTo("+5");
    }

    @Test
    void update_halfLifetime_risesHalfway() {
        number.update(FloatingNumber.LIFETIME_SECONDS / 2f);

        assertThat(number.position().y()).isCloseTo(FloatingNumber.RISE_UNITS / 2f, offset(1e-5f));
    }

    @Test
    void update_halfLifetime_fadesHalfway() {
        number.update(FloatingNumber.LIFETIME_SECONDS / 2f);

        assertThat(number.opacity()).isCloseTo(0.5f, offset(1e-5f));
    }

    @Test
    void update_fullLifetime_expires() {
        number.update(FloatingNumber.LIFETIME_SECONDS);

        assertThat(number.isExpired()).isTrue();
    }

    @Test
    void update_negativeTime_doesNotAge() {
        number.update(-1f);

        assertThat(number.opacity()).isEqualTo(1f);
    }
}
