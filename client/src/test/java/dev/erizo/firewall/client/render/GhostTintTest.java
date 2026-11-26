package dev.erizo.firewall.client.render;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class GhostTintTest {

    @Test
    void forValidity_whenCanPlace_isValid() {
        assertThat(GhostTint.forValidity(true)).isEqualTo(GhostTint.VALID);
    }

    @Test
    void forValidity_whenCannotPlace_isInvalid() {
        assertThat(GhostTint.forValidity(false)).isEqualTo(GhostTint.INVALID);
    }
}
