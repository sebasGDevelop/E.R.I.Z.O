package dev.erizo.firewall.client.hud;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CallOfferTest {

    @Test
    void label_showsTheWaveAndTheBonus() {
        assertThat(new CallOffer(3, 40).label()).isEqualTo("Call wave 3 (+40)");
    }

    @Test
    void label_withNoBonus_stillShowsZero() {
        assertThat(new CallOffer(1, 0).label()).isEqualTo("Call wave 1 (+0)");
    }
}
