package dev.erizo.firewall.client.render;

import static org.assertj.core.api.Assertions.assertThat;

import com.badlogic.gdx.graphics.Color;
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

    @Test
    void color_valid_isGreen() {
        assertThat(GhostTint.VALID.color()).isEqualTo(Color.LIME);
    }

    @Test
    void color_invalid_isRed() {
        assertThat(GhostTint.INVALID.color()).isEqualTo(Color.RED);
    }
}
