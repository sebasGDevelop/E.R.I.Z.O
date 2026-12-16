package dev.erizo.firewall.content;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class WaveSetVersionTest {

    private static List<WaveDefinition> waves(int wormies) {
        return List.of(new WaveDefinition(1, List.of(new WaveGroupDefinition("wormy", wormies, 10, 0))));
    }

    @Test
    void of_sameWaves_isTheSameVersion() {
        assertThat(WaveSetVersion.of(waves(5))).isEqualTo(WaveSetVersion.of(waves(5)));
    }

    @Test
    void of_oneGroupChanged_isAnotherVersion() {
        assertThat(WaveSetVersion.of(waves(5))).isNotEqualTo(WaveSetVersion.of(waves(6)));
    }
}
